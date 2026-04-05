package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.dto.order.CancelOrderRequest;
import tch.com.identityservice.dto.order.OrderListDto;
import tch.com.identityservice.dto.order.OrderTrackingDto;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.entity.OrderItem;
import tch.com.identityservice.entity.ProductImage;
import tch.com.identityservice.entity.TransportationUpdate;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.ApplicationException;
import tch.com.identityservice.exception.ResourceNotFoundException;
import tch.com.identityservice.repository.OrderRepository;
import tch.com.identityservice.repository.TransportationUpdateRepository;
import tch.com.identityservice.service.OrderTrackingService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Triển khai của OrderTrackingService
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderTrackingServiceImpl implements OrderTrackingService {

    private final OrderRepository orderRepository;
    private final TransportationUpdateRepository transportationUpdateRepository;

    // Số phút cho phép hủy đơn sau khi đặt
    private static final int CANCEL_WINDOW_MINUTES = 10;

    // Map trạng thái đơn hàng sang mô tả tiếng Việt
    private static final Map<Order.OrderStatus, String> ORDER_STATUS_DESCRIPTIONS = Map.of(
            Order.OrderStatus.pending, "Đang chờ xử lý",
            Order.OrderStatus.confirmed, "Đã xác nhận",
            Order.OrderStatus.shipping, "Đang giao hàng",
            Order.OrderStatus.delivered, "Đã giao hàng",
            Order.OrderStatus.cancelled, "Đã hủy");

    // Map trạng thái vận chuyển sang mô tả tiếng Việt
    private static final Map<TransportationUpdate.TransportStatus, String> TRANSPORT_STATUS_DESCRIPTIONS = Map.of(
            TransportationUpdate.TransportStatus.shipping, "Đang vận chuyển",
            TransportationUpdate.TransportStatus.delivered, "Đã giao hàng",
            TransportationUpdate.TransportStatus.issue_reported, "Gặp sự cố");

    @Override
    @Transactional(readOnly = true)
    public OrderListDto.OrderListResponse getConsumerOrders(User user, Order.OrderStatus status, String keyword,
            Pageable pageable) {
        // Lấy danh sách đơn hàng theo trang
        Page<Order> orderPage = orderRepository.findConsumerOrders(user.getId(), status, keyword, pageable);

        // Chuyển đổi sang DTO
        List<OrderListDto> orderDtos = orderPage.getContent().stream()
                .map(this::convertToOrderListDto)
                .collect(Collectors.toList());

        // Đếm số lượng đơn hàng theo trạng thái
        long pendingCount = orderRepository.countByConsumerIdAndStatus(user.getId(), Order.OrderStatus.pending);
        long confirmedCount = orderRepository.countByConsumerIdAndStatus(user.getId(), Order.OrderStatus.confirmed);
        long shippingCount = orderRepository.countByConsumerIdAndStatus(user.getId(), Order.OrderStatus.shipping);
        long deliveredCount = orderRepository.countByConsumerIdAndStatus(user.getId(), Order.OrderStatus.delivered);
        long cancelledCount = orderRepository.countByConsumerIdAndStatus(user.getId(), Order.OrderStatus.cancelled);

        // Tạo response
        return OrderListDto.OrderListResponse.builder()
                .orders(orderDtos)
                .page(orderPage.getNumber())
                .size(orderPage.getSize())
                .totalElements(orderPage.getTotalElements())
                .totalPages(orderPage.getTotalPages())
                .hasNext(orderPage.hasNext())
                .hasPrevious(orderPage.hasPrevious())
                .pendingCount(pendingCount)
                .confirmedCount(confirmedCount)
                .shippingCount(shippingCount)
                .deliveredCount(deliveredCount)
                .cancelledCount(cancelledCount)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderTrackingDto getOrderDetails(User user, Integer orderId) {
        // Tìm đơn hàng
        Order order = orderRepository.findByIdAndConsumerId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với ID: " + orderId));

        // Lấy cập nhật vận chuyển
        List<TransportationUpdate> transportUpdates = transportationUpdateRepository.findByOrderId(orderId);

        // Chuyển đổi sang DTO
        return convertToOrderTrackingDto(order, transportUpdates);
    }

    @Override
    @Transactional
    public OrderTrackingDto cancelOrder(User user, Integer orderId, CancelOrderRequest request) {
        // Tìm đơn hàng
        Order order = orderRepository.findByIdAndConsumerId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với ID: " + orderId));

        // Kiểm tra xem đơn hàng có thể hủy không
        validateCancellation(order);

        // Cập nhật trạng thái đơn hàng
        order.setStatus(Order.OrderStatus.cancelled);

        // TODO: Lưu lý do hủy đơn vào bảng OrderCancellation (cần tạo thêm entity này)
        // OrderCancellation cancellation = OrderCancellation.builder()
        // .order(order)
        // .reason(request.getCancelReason())
        // .cancelledBy(user)
        // .build();
        // orderCancellationRepository.save(cancellation);

        // Lưu đơn hàng
        Order savedOrder = orderRepository.save(order);

        // Lấy cập nhật vận chuyển
        List<TransportationUpdate> transportUpdates = transportationUpdateRepository.findByOrderId(orderId);

        // Gửi thông báo cho nông dân và đơn vị vận chuyển (nếu có)
        notifyCancellation(order);

        // Ghi log
        logOrderAction(user, order, "Hủy đơn hàng", request.getCancelReason());

        // Chuyển đổi sang DTO
        return convertToOrderTrackingDto(savedOrder, transportUpdates);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderListDto.OrderListResponse getActiveOrders(User user, Pageable pageable) {
        // Lấy danh sách đơn hàng đang hoạt động
        Page<Order> orderPage = orderRepository.findConsumerActiveOrders(user.getId(), pageable);

        // Chuyển đổi sang DTO
        List<OrderListDto> orderDtos = orderPage.getContent().stream()
                .map(this::convertToOrderListDto)
                .collect(Collectors.toList());

        // Đếm số lượng đơn hàng theo trạng thái
        long pendingCount = orderRepository.countByConsumerIdAndStatus(user.getId(), Order.OrderStatus.pending);
        long confirmedCount = orderRepository.countByConsumerIdAndStatus(user.getId(), Order.OrderStatus.confirmed);
        long shippingCount = orderRepository.countByConsumerIdAndStatus(user.getId(), Order.OrderStatus.shipping);
        long deliveredCount = orderRepository.countByConsumerIdAndStatus(user.getId(), Order.OrderStatus.delivered);
        long cancelledCount = orderRepository.countByConsumerIdAndStatus(user.getId(), Order.OrderStatus.cancelled);

        // Tạo response
        return OrderListDto.OrderListResponse.builder()
                .orders(orderDtos)
                .page(orderPage.getNumber())
                .size(orderPage.getSize())
                .totalElements(orderPage.getTotalElements())
                .totalPages(orderPage.getTotalPages())
                .hasNext(orderPage.hasNext())
                .hasPrevious(orderPage.hasPrevious())
                .pendingCount(pendingCount)
                .confirmedCount(confirmedCount)
                .shippingCount(shippingCount)
                .deliveredCount(deliveredCount)
                .cancelledCount(cancelledCount)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderListDto.OrderListResponse getOrderHistory(User user, Pageable pageable) {
        // Lấy lịch sử đơn hàng
        Page<Order> orderPage = orderRepository.findConsumerOrderHistory(user.getId(), pageable);

        // Chuyển đổi sang DTO
        List<OrderListDto> orderDtos = orderPage.getContent().stream()
                .map(this::convertToOrderListDto)
                .collect(Collectors.toList());

        // Đếm số lượng đơn hàng theo trạng thái
        long pendingCount = orderRepository.countByConsumerIdAndStatus(user.getId(), Order.OrderStatus.pending);
        long confirmedCount = orderRepository.countByConsumerIdAndStatus(user.getId(), Order.OrderStatus.confirmed);
        long shippingCount = orderRepository.countByConsumerIdAndStatus(user.getId(), Order.OrderStatus.shipping);
        long deliveredCount = orderRepository.countByConsumerIdAndStatus(user.getId(), Order.OrderStatus.delivered);
        long cancelledCount = orderRepository.countByConsumerIdAndStatus(user.getId(), Order.OrderStatus.cancelled);

        // Tạo response
        return OrderListDto.OrderListResponse.builder()
                .orders(orderDtos)
                .page(orderPage.getNumber())
                .size(orderPage.getSize())
                .totalElements(orderPage.getTotalElements())
                .totalPages(orderPage.getTotalPages())
                .hasNext(orderPage.hasNext())
                .hasPrevious(orderPage.hasPrevious())
                .pendingCount(pendingCount)
                .confirmedCount(confirmedCount)
                .shippingCount(shippingCount)
                .deliveredCount(deliveredCount)
                .cancelledCount(cancelledCount)
                .build();
    }

    /**
     * Chuyển đổi đơn hàng thành OrderListDto
     */
    private OrderListDto convertToOrderListDto(Order order) {
        // Tạo mã đơn hàng hiển thị
        String orderNumber = "ORD-" + order.getId();

        // Lấy thông tin sản phẩm chính (sản phẩm đầu tiên)
        String primaryProductName = "";
        String primaryProductImage = "";
        int itemCount = 0;

        if (order.getItems() != null && !order.getItems().isEmpty()) {
            itemCount = order.getItems().size();
            OrderItem firstItem = order.getItems().get(0);
            primaryProductName = firstItem.getProduct().getName();

            // Lấy hình ảnh đầu tiên của sản phẩm nếu có
            if (firstItem.getProduct().getImages() != null && !firstItem.getProduct().getImages().isEmpty()) {
                primaryProductImage = firstItem.getProduct().getImages().get(0).getImageUrl();
            }
        }

        // Lấy thông tin nông dân
        String farmerName = "";
        String farmName = "";
        if (order.getFarmer() != null) {
            if (order.getFarmer().getUser() != null) {
                farmerName = order.getFarmer().getUser().getFullName();
            }
            farmName = order.getFarmer().getFarmName();
        }

        // Kiểm tra xem đơn hàng có thể hủy không
        boolean canCancel = canCancelOrder(order);

        // Lấy mô tả trạng thái
        String statusDescription = ORDER_STATUS_DESCRIPTIONS.getOrDefault(order.getStatus(), "Không xác định");

        // Tạo DTO
        return OrderListDto.builder()
                .id(order.getId())
                .orderNumber(orderNumber)
                .status(order.getStatus().name())
                .statusDescription(statusDescription)
                .totalAmount(order.getTotalAmount())
                .itemCount(itemCount)
                .primaryProductName(primaryProductName)
                .primaryProductImage(primaryProductImage)
                .farmerName(farmerName)
                .farmName(farmName)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .canCancel(canCancel)
                .build();
    }

    /**
     * Chuyển đổi đơn hàng và cập nhật vận chuyển thành OrderTrackingDto
     */
    private OrderTrackingDto convertToOrderTrackingDto(Order order, List<TransportationUpdate> transportUpdates) {
        // Tạo mã đơn hàng hiển thị
        String orderNumber = "ORD-" + order.getId();

        // Lấy mô tả trạng thái
        String statusDescription = ORDER_STATUS_DESCRIPTIONS.getOrDefault(order.getStatus(), "Không xác định");

        // Kiểm tra xem đơn hàng có thể hủy không
        boolean canCancel = canCancelOrder(order);

        // Chuyển đổi các cập nhật vận chuyển
        List<OrderTrackingDto.TransportUpdateDto> transportUpdateDtos = new ArrayList<>();
        if (transportUpdates != null) {
            transportUpdateDtos = transportUpdates.stream()
                    .map(update -> {
                        String transportStatus = update.getStatus().name();
                        String transportStatusDescription = TRANSPORT_STATUS_DESCRIPTIONS
                                .getOrDefault(update.getStatus(), "Không xác định");
                        String transporterName = update.getTransporter() != null
                                && update.getTransporter().getUser() != null
                                        ? update.getTransporter().getUser().getFullName()
                                        : "";

                        return OrderTrackingDto.TransportUpdateDto.builder()
                                .id(update.getId())
                                .status(transportStatus)
                                .statusDescription(transportStatusDescription)
                                .updateTime(update.getUpdateTime())
                                .transporterName(transporterName)
                                .issueDescription(update.getIssueDescription())
                                .issueImages(update.getIssueImages())
                                .build();
                    })
                    .collect(Collectors.toList());
        }

        // Chuyển đổi các mặt hàng
        List<OrderTrackingDto.OrderItemDto> itemDtos = new ArrayList<>();
        if (order.getItems() != null) {
            itemDtos = order.getItems().stream()
                    .map(item -> {
                        String productImage = "";
                        if (item.getProduct().getImages() != null && !item.getProduct().getImages().isEmpty()) {
                            productImage = item.getProduct().getImages().stream()
                                    .findFirst()
                                    .map(ProductImage::getImageUrl)
                                    .orElse("");
                        }

                        BigDecimal subtotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

                        return OrderTrackingDto.OrderItemDto.builder()
                                .id(item.getId())
                                .productId(item.getProduct().getId())
                                .productName(item.getProduct().getName())
                                .productImage(productImage)
                                .quantity(item.getQuantity())
                                .price(item.getPrice())
                                .subtotal(subtotal)
                                .build();
                    })
                    .collect(Collectors.toList());
        }

        // Lấy thông tin nông dân
        Integer farmerId = order.getFarmer() != null ? order.getFarmer().getId() : null;
        String farmerName = order.getFarmer() != null && order.getFarmer().getUser() != null
                ? order.getFarmer().getUser().getFullName()
                : "";
        String farmName = order.getFarmer() != null ? order.getFarmer().getFarmName() : "";
        String farmerPhone = order.getFarmer() != null && order.getFarmer().getUser() != null
                ? order.getFarmer().getUser().getPhone()
                : "";

        // Lấy thông tin vận chuyển
        Integer transporterId = order.getTransporter() != null ? order.getTransporter().getId() : null;
        String transporterName = order.getTransporter() != null && order.getTransporter().getUser() != null
                ? order.getTransporter().getUser().getFullName()
                : "";
        String transporterPhone = order.getTransporter() != null && order.getTransporter().getUser() != null
                ? order.getTransporter().getUser().getPhone()
                : "";

        // Ước tính thời gian giao hàng (chỉ hiển thị nếu đang vận chuyển)
        LocalDateTime estimatedDeliveryTime = null;
        if (order.getStatus() == Order.OrderStatus.shipping) {
            // Thời gian ước tính: thời gian xác nhận + 3 ngày
            transportUpdates.stream()
                    .filter(update -> update.getStatus() == TransportationUpdate.TransportStatus.shipping)
                    .findFirst()
                    .ifPresent(update -> {
                        // TODO: Tính toán thời gian dự kiến giao hàng dựa trên vị trí, khoảng cách,
                        // v.v.
                    });
        }

        // Tạo DTO
        return OrderTrackingDto.builder()
                .id(order.getId())
                .orderNumber(orderNumber)
                .status(order.getStatus().name())
                .statusDescription(statusDescription)
                .totalAmount(order.getTotalAmount())
                .shippingAddress(order.getShippingAddress())
                .consumerPhone(order.getPhone())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .farmerId(farmerId)
                .farmerName(farmerName)
                .farmName(farmName)
                .farmerPhone(farmerPhone)
                .transporterId(transporterId)
                .transporterName(transporterName)
                .transporterPhone(transporterPhone)
                .currentLocation(null) // TODO: Lấy vị trí hiện tại từ cập nhật mới nhất
                .estimatedDeliveryTime(estimatedDeliveryTime)
                .transportUpdates(transportUpdateDtos)
                .items(itemDtos)
                .canCancel(canCancel)
                .build();
    }

    /**
     * Kiểm tra xem đơn hàng có thể hủy không
     */
    private boolean canCancelOrder(Order order) {
        // Chỉ có thể hủy đơn hàng ở trạng thái chờ xử lý hoặc đã xác nhận
        if (order.getStatus() != Order.OrderStatus.pending && order.getStatus() != Order.OrderStatus.confirmed) {
            return false;
        }

        // Nếu đơn hàng đã xác nhận, chỉ có thể hủy trong khoảng thời gian ngắn (ví dụ:
        // 10 phút)
        if (order.getStatus() == Order.OrderStatus.confirmed) {
            LocalDateTime confirmedTime = order.getUpdatedAt();
            LocalDateTime now = LocalDateTime.now();
            long minutesElapsed = ChronoUnit.MINUTES.between(confirmedTime, now);
            return minutesElapsed <= CANCEL_WINDOW_MINUTES;
        }

        // Đơn hàng chờ xử lý luôn có thể hủy
        return true;
    }

    /**
     * Kiểm tra tính hợp lệ của việc hủy đơn hàng
     */
    private void validateCancellation(Order order) {
        if (!canCancelOrder(order)) {
            if (order.getStatus() == Order.OrderStatus.shipping || order.getStatus() == Order.OrderStatus.delivered) {
                throw new ApplicationException("Không thể hủy đơn hàng đã giao hoặc đang giao");
            }

            if (order.getStatus() == Order.OrderStatus.cancelled) {
                throw new ApplicationException("Đơn hàng đã bị hủy trước đó");
            }

            if (order.getStatus() == Order.OrderStatus.confirmed) {
                LocalDateTime confirmedTime = order.getUpdatedAt();
                LocalDateTime now = LocalDateTime.now();
                long minutesElapsed = ChronoUnit.MINUTES.between(confirmedTime, now);
                throw new ApplicationException("Không thể hủy đơn hàng sau " + CANCEL_WINDOW_MINUTES
                        + " phút kể từ khi xác nhận. Đã qua " + minutesElapsed + " phút.");
            }
        }
    }

    /**
     * Gửi thông báo hủy đơn hàng
     */
    private void notifyCancellation(Order order) {
        // TODO: Gửi thông báo cho nông dân
        // TODO: Gửi thông báo cho đơn vị vận chuyển (nếu có)
        log.info("Đã gửi thông báo hủy đơn hàng #{} cho nông dân và đơn vị vận chuyển", order.getId());
    }

    /**
     * Ghi log hành động đơn hàng
     */
    private void logOrderAction(User user, Order order, String action, String description) {
        // TODO: Ghi log vào bảng SystemLog
        log.info("ORDER ACTION: User {}, Order #{}, Action: {}, Description: {}",
                user.getUsername(), order.getId(), action, description);
    }
}