package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.dto.request.farmer.OrderConfirmDeliveryRequest;
import tch.com.identityservice.dto.request.farmer.OrderFilterRequest;
import tch.com.identityservice.dto.response.farmer.*;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.entity.OrderItem;
import tch.com.identityservice.entity.TransportationUpdate;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.AppException;
import tch.com.identityservice.exception.ErrorCode;
import tch.com.identityservice.repository.OrderItemRepository;
import tch.com.identityservice.repository.OrderRepository;
import tch.com.identityservice.repository.TransportUpdateRepository;
import tch.com.identityservice.service.interfaces.FarmerOrderService;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FarmerOrderServiceImpl implements FarmerOrderService {

        private final OrderRepository orderRepository;
        private final OrderItemRepository orderItemRepository;
        private final TransportUpdateRepository transportUpdateRepository;

        @Override
        public OrderListResponse getOrders(User farmer, OrderFilterRequest filterRequest) {
                // Xác định sắp xếp theo thời gian cập nhật gần nhất
                Sort sort = Sort.by(Sort.Direction.DESC, "updatedAt");

                // Tạo pageable từ request
                Pageable pageable = PageRequest.of(
                                filterRequest.getPage() != null ? filterRequest.getPage() : 0,
                                filterRequest.getSize() != null ? filterRequest.getSize() : 10,
                                sort);

                // Lấy danh sách đơn hàng từ repository với các bộ lọc
                Page<Order> orderPage;

                // Nếu là lấy lịch sử đơn hàng
                if (Boolean.TRUE.equals(filterRequest.getIsHistory())) {
                        orderPage = orderRepository.findFarmerCompletedOrders(
                                        farmer.getId(),
                                        filterRequest.getKeyword(),
                                        pageable);
                } else {
                        // Lấy đơn hàng đang xử lý
                        orderPage = orderRepository.findFarmerActiveOrders(
                                        farmer.getId(),
                                        filterRequest.getStatus(),
                                        filterRequest.getKeyword(),
                                        pageable);
                }

                // Chuyển đổi kết quả sang DTO
                List<OrderSummaryResponse> orders = orderPage.getContent().stream()
                                .map(this::mapToOrderSummary)
                                .collect(Collectors.toList());

                // Tạo response
                return OrderListResponse.builder()
                                .orders(orders)
                                .totalPages(orderPage.getTotalPages())
                                .totalElements(orderPage.getTotalElements())
                                .currentPage(orderPage.getNumber())
                                .pageSize(orderPage.getSize())
                                .build();
        }

        @Override
        public OrderDetailResponse getOrderDetail(User farmer, Integer orderId) {
                // Lấy thông tin đơn hàng
                Order order = getOrderByIdAndFarmerId(orderId, farmer.getId());

                return mapToOrderDetail(order);
        }

        @Override
        public OrderDetailResponse getOrderTransportDetail(User farmer, Integer orderId) {
                // Lấy thông tin đơn hàng
                Order order = getOrderByIdAndFarmerId(orderId, farmer.getId());

                // Tương tự như getOrderDetail nhưng có thể tập trung vào thông tin vận chuyển
                return mapToOrderDetail(order);
        }

        @Override
        @Transactional
        public OrderDetailResponse confirmOrderDelivery(User farmer, OrderConfirmDeliveryRequest request) {
                // Lấy thông tin đơn hàng
                Order order = getOrderByIdAndFarmerId(request.getOrderId(), farmer.getId());

                // Kiểm tra trạng thái đơn hàng
                if (order.getStatus() != Order.OrderStatus.delivered) {
                        throw new AppException(ErrorCode.INVALID_REQUEST,
                                        "Đơn hàng chưa được giao, không thể xác nhận");
                }

                // Cập nhật trạng thái đơn hàng thành completed
                order.setStatus(Order.OrderStatus.valueOf("completed"));
                order.setUpdatedAt(LocalDateTime.now());

                // Lưu ghi chú nếu có
                if (request.getNote() != null && !request.getNote().trim().isEmpty()) {
                        // TODO: Nếu có field note trong Order, uncomment dòng dưới
                        // order.setNote(request.getNote());
                }

                // Lưu đơn hàng
                Order savedOrder = orderRepository.save(order);

                // Trả về thông tin đơn hàng đã cập nhật
                return mapToOrderDetail(savedOrder);
        }

        @Override
        public OrderCountSummary getOrderCounts(User farmer) {
                OrderCountSummary summary = new OrderCountSummary();

                // Lấy số lượng đơn hàng theo từng trạng thái
                summary.setPendingCount(
                                orderRepository.countByFarmerIdAndStatus(farmer.getId(), Order.OrderStatus.pending));
                summary.setConfirmedCount(
                                orderRepository.countByFarmerIdAndStatus(farmer.getId(), Order.OrderStatus.confirmed));
                summary.setShippingCount(
                                orderRepository.countByFarmerIdAndStatus(farmer.getId(), Order.OrderStatus.shipping));
                summary.setDeliveredCount(
                                orderRepository.countByFarmerIdAndStatus(farmer.getId(), Order.OrderStatus.delivered));

                // Trạng thái completed có thể cần thêm vào enum
                try {
                        Order.OrderStatus completedStatus = Order.OrderStatus.valueOf("completed");
                        summary.setCompletedCount(
                                        orderRepository.countByFarmerIdAndStatus(farmer.getId(), completedStatus));
                } catch (IllegalArgumentException e) {
                        log.warn("Trạng thái 'completed' không tồn tại trong enum OrderStatus");
                        summary.setCompletedCount(0);
                }

                summary.setCancelledCount(
                                orderRepository.countByFarmerIdAndStatus(farmer.getId(), Order.OrderStatus.cancelled));

                // Tính tổng số lượng đơn hàng
                summary.setTotalCount(
                                summary.getPendingCount() +
                                                summary.getConfirmedCount() +
                                                summary.getShippingCount() +
                                                summary.getDeliveredCount() +
                                                summary.getCompletedCount() +
                                                summary.getCancelledCount());

                return summary;
        }

        // Helper methods
        private Order getOrderByIdAndFarmerId(Integer orderId, Integer farmerId) {
                return orderRepository.findByIdAndFarmerId(orderId, farmerId)
                                .orElseThrow(() -> new AppException(ErrorCode.RESOURCE_NOT_FOUND,
                                                "Không tìm thấy đơn hàng"));
        }

        private OrderSummaryResponse mapToOrderSummary(Order order) {
                // Lấy số lượng sản phẩm trong đơn hàng
                int totalItems = (int) orderItemRepository.countByOrderId(order.getId());

                // Lấy trạng thái vận chuyển mới nhất
                String latestTransportStatus = null;
                List<TransportationUpdate> updates = transportUpdateRepository
                                .findByOrderIdOrderByUpdateTimeDesc(order.getId());
                if (!updates.isEmpty()) {
                        latestTransportStatus = updates.get(0).getStatus().toString();
                }

                // Gỉa định Order có field code, nếu không có thì tạo một mã đơn hàng dựa trên
                // ID
                String orderCode = "ORD" + String.format("%06d", order.getId());

                return OrderSummaryResponse.builder()
                                .id(order.getId())
                                .orderCode(orderCode)
                                .consumerName(order.getConsumer().getFullName())
                                .totalAmount(order.getTotalAmount())
                                .status(order.getStatus().toString())
                                .createdAt(order.getCreatedAt())
                                .updatedAt(order.getUpdatedAt())
                                .totalItems(totalItems)
                                .latestTransportStatus(latestTransportStatus)
                                .build();
        }

        private OrderDetailResponse mapToOrderDetail(Order order) {
                // Lấy danh sách các sản phẩm trong đơn hàng
                List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());

                // Lấy danh sách cập nhật vận chuyển
                List<TransportationUpdate> updates = transportUpdateRepository
                                .findByOrderIdOrderByUpdateTimeDesc(order.getId());

                // Chuyển đổi các đối tượng sang DTO
                List<OrderItemResponse> itemResponses = items.stream()
                                .map(this::mapToOrderItemResponse)
                                .collect(Collectors.toList());

                List<TransportUpdateResponse> updateResponses = updates.stream()
                                .map(this::mapToTransportUpdateResponse)
                                .collect(Collectors.toList());

                // Kiểm tra có thể xác nhận giao hàng không
                boolean canConfirmDelivery = order.getStatus() == Order.OrderStatus.delivered;

                // Gỉa định Order có field code, nếu không có thì tạo một mã đơn hàng dựa trên
                // ID
                String orderCode = "ORD" + String.format("%06d", order.getId());

                // Lấy thông tin người dùng
                String consumerPhone = order.getConsumer().getPhone() != null ? order.getConsumer().getPhone()
                                : "Không có";

                return OrderDetailResponse.builder()
                                .id(order.getId())
                                .orderCode(orderCode)
                                .consumerName(order.getConsumer().getFullName())
                                .consumerEmail(order.getConsumer().getEmail())
                                .consumerPhone(consumerPhone)
                                .totalAmount(order.getTotalAmount())
                                .status(order.getStatus().toString())
                                .shippingAddress(order.getShippingAddress())
                                .phone(order.getPhone())
                                .items(itemResponses)
                                .transportUpdates(updateResponses)
                                .createdAt(order.getCreatedAt())
                                .updatedAt(order.getUpdatedAt())
                                .canConfirmDelivery(canConfirmDelivery)
                                .build();
        }

        private OrderItemResponse mapToOrderItemResponse(OrderItem item) {
                String productName = item.getProduct().getName();
                String imageUrl = "Không có hình ảnh"; // Giả sử nếu không có field imageUrl

                return OrderItemResponse.builder()
                                .id(item.getId())
                                .productId(item.getProduct().getId())
                                .productName(productName)
                                .productImageUrl(imageUrl)
                                .quantity(item.getQuantity())
                                .price(item.getPrice())
                                .subTotal(item.getPrice().multiply(new java.math.BigDecimal(item.getQuantity())))
                                .build();
        }

        private TransportUpdateResponse mapToTransportUpdateResponse(TransportationUpdate update) {
                List<String> issueImagesList = null;

                // Nếu có hình ảnh, phân tách chuỗi để tạo danh sách
                if (update.getIssueImages() != null && !update.getIssueImages().isEmpty()) {
                        issueImagesList = Arrays.asList(update.getIssueImages().split(","));
                }

                String transporterName = "Không có thông tin";
                String transporterPhone = "Không có thông tin";

                if (update.getTransporter() != null) {
                        // Lấy thông tin công ty vận chuyển
                        transporterName = update.getTransporter().getCompanyName();

                        // Lấy thông tin liên hệ
                        if (update.getTransporter().getUser() != null) {
                                transporterPhone = update.getTransporter().getUser().getPhone() != null
                                                ? update.getTransporter().getUser().getPhone()
                                                : update.getTransporter().getContactInfo();
                        } else {
                                transporterPhone = update.getTransporter().getContactInfo();
                        }
                }

                return TransportUpdateResponse.builder()
                                .id(update.getId())
                                .transporterName(transporterName)
                                .transporterPhone(transporterPhone)
                                .status(update.getStatus().toString())
                                .updateTime(update.getUpdateTime())
                                .issueDescription(update.getIssueDescription())
                                .issueImages(issueImagesList)
                                .build();
        }
}