package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import tch.com.identityservice.dto.request.transporter.UpdateTransportStatusRequest;
import tch.com.identityservice.dto.response.transporter.OrderDetailResponse;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.repository.OrderRepository;
import tch.com.identityservice.service.TransporterOrderService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransporterOrderServiceImpl implements TransporterOrderService {

        private final OrderRepository orderRepository;

        @Override
        public List<OrderDetailResponse> getAllOrders(String status, int page, int size) {
                PageRequest pageRequest = PageRequest.of(page, size);
                List<Order> orders = orderRepository.findAll(pageRequest).getContent();

                if (status != null && !status.isEmpty()) {
                        orders = orders.stream()
                                        .filter(order -> order.getStatus().name().equals(status))
                                        .collect(Collectors.toList());
                }

                return orders.stream()
                                .map(this::convertToOrderDetailResponse)
                                .collect(Collectors.toList());
        }

        @Override
        public OrderDetailResponse getOrderDetail(Integer orderId) {
                Order order = orderRepository.findById(orderId)
                                .orElseThrow(() -> new RuntimeException("Order not found"));
                return convertToOrderDetailResponse(order);
        }

        @Override
        public OrderDetailResponse updateTransportStatus(UpdateTransportStatusRequest request) {
                Order order = orderRepository.findById(request.getOrderId())
                                .orElseThrow(() -> new RuntimeException("Order not found"));

                order.setStatus(Order.OrderStatus.valueOf(request.getStatus()));
                order = orderRepository.save(order);

                return convertToOrderDetailResponse(order);
        }

        private OrderDetailResponse convertToOrderDetailResponse(Order order) {
                return OrderDetailResponse.builder()
                                .orderId(order.getId())
                                .orderStatus(order.getStatus().name())
                                .orderDate(order.getCreatedAt())
                                .consumerName(order.getConsumer().getFullName())
                                .consumerPhone(order.getConsumer().getPhone())
                                .shippingAddress(order.getShippingAddress())
                                .orderAmount(order.getTotalAmount())
                                .items(order.getItems().stream()
                                                .map(item -> OrderDetailResponse.OrderItemDetail.builder()
                                                                .itemId(item.getId())
                                                                .productName(item.getProduct().getName())
                                                                .quantity(item.getQuantity())
                                                                .unitPrice(item.getPrice())
                                                                .totalPrice(item.getPrice()
                                                                                .multiply(new java.math.BigDecimal(
                                                                                                item.getQuantity())))
                                                                .build())
                                                .collect(Collectors.toList()))
                                .transportUpdates(order.getTransportUpdates().stream()
                                                .map(update -> OrderDetailResponse.TransportUpdateDetail.builder()
                                                                .updateId(update.getId())
                                                                .status(update.getStatus().name())
                                                                .updateTime(update.getUpdateTime())
                                                                .issueDescription(update.getIssueDescription())
                                                                .issueImages(update.getIssueImages())
                                                                .build())
                                                .collect(Collectors.toList()))
                                .build();
        }
}