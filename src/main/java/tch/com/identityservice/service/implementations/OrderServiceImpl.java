package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.dto.response.OrderResponse;
import tch.com.identityservice.entity.*;
import tch.com.identityservice.exception.ApplicationException;
import tch.com.identityservice.exception.ResourceNotFoundException;
import tch.com.identityservice.repository.OrderRepository;
import tch.com.identityservice.repository.ProductRepository;
import tch.com.identityservice.service.interfaces.OrderService;
import tch.com.identityservice.service.interfaces.QRCodeService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final QRCodeService qrCodeService;
    private final EntityManager entityManager;

    @Override
    @Transactional
    public OrderResponse createOrderFromCart(User user, Cart cart) {
        log.info("Tạo đơn hàng từ giỏ hàng cho người dùng: {}", user.getUsername());

        // Nhóm các sản phẩm theo farmer
        Map<Farmer, List<CartItem>> itemsByFarmer = new HashMap<>();
        for (CartItem cartItem : cart.getItems()) {
            Farmer farmer = cartItem.getProduct().getFarmer();
            itemsByFarmer.computeIfAbsent(farmer, k -> new ArrayList<>()).add(cartItem);
        }

        // Tạo đơn hàng riêng cho từng farmer
        List<Order> orders = new ArrayList<>();
        for (Map.Entry<Farmer, List<CartItem>> entry : itemsByFarmer.entrySet()) {
            Farmer farmer = entry.getKey();
            List<CartItem> farmerItems = entry.getValue();

            // Tính tổng tiền cho đơn hàng của farmer này
            BigDecimal totalAmount = farmerItems.stream()
                    .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // Tạo mã đơn hàng
            String orderCode = generateOrderCode();

            // Tạo đơn hàng mới
            Order order = Order.builder()
                    .orderCode(orderCode)
                    .consumer(user)
                    .farmer(farmer)
                    .totalAmount(totalAmount)
                    .status(Order.OrderStatus.pending)
                    .shippingAddress(user.getAddress())
                    .phone(user.getPhone())
                    .items(new ArrayList<>())
                    .build();

            // Lưu đơn hàng để có ID
            Order savedOrder = orderRepository.save(order);

            // Tạo các mục đơn hàng
            List<OrderItem> orderItems = farmerItems.stream()
                    .map(cartItem -> {
                        Product product = cartItem.getProduct();
                        return OrderItem.builder()
                                .order(savedOrder)
                                .product(product)
                                .quantity(cartItem.getQuantity())
                                .price(product.getPrice())
                                .build();
                    })
                    .collect(Collectors.toList());

            savedOrder.setItems(orderItems);
            orders.add(orderRepository.save(savedOrder));
            log.info("Đã tạo đơn hàng mới với ID: {} cho farmer: {}", savedOrder.getId(), farmer.getFarmName());
        }

        // Lấy đơn hàng đầu tiên để trả về
        Order firstOrder = orders.get(0);

        // Tạo mã QR cho đơn hàng
        String qrCode = qrCodeService.generateOrderQRCode(firstOrder);

        // Chuyển đổi thành OrderResponse
        return OrderResponse.builder()
                .id(firstOrder.getId())
                .orderCode(firstOrder.getOrderCode())
                .qrCode(qrCode)
                .consumerName(firstOrder.getConsumer().getFullName())
                .farmerName(firstOrder.getFarmer().getUser().getFullName())
                .farmName(firstOrder.getFarmer().getFarmName())
                .farmAddress(firstOrder.getFarmer().getFarmAddress())
                .totalAmount(firstOrder.getTotalAmount())
                .status(firstOrder.getStatus().name())
                .shippingAddress(firstOrder.getShippingAddress())
                .phone(firstOrder.getPhone())
                .items(firstOrder.getItems().stream()
                        .map(item -> OrderResponse.OrderItemResponse.builder()
                                .id(item.getId())
                                .productName(item.getProduct().getName())
                                .productImage(getFirstProductImageUrl(item.getProduct()))
                                .originInfo(item.getProduct().getOriginInfo())
                                .quantity(item.getQuantity())
                                .price(item.getPrice())
                                .subTotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                                .build())
                        .collect(Collectors.toList()))
                .createdAt(firstOrder.getCreatedAt())
                .updatedAt(firstOrder.getUpdatedAt())
                .build();
    }

    private String getFirstProductImageUrl(Product product) {
        return product.getImages().stream()
                .findFirst()
                .map(ProductImage::getImageUrl)
                .orElse(null);
    }

    private String generateOrderCode() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return "ORDER_" + now.format(formatter);
    }

    @Override
    public Order getOrderByIdAndConsumer(Integer orderId, User consumer) {
        log.info("Lấy thông tin đơn hàng: {} của khách hàng: {}", orderId, consumer.getUsername());

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Order> query = cb.createQuery(Order.class);
        Root<Order> root = query.from(Order.class);

        query.select(root)
                .where(cb.and(
                        cb.equal(root.get("id"), orderId),
                        cb.equal(root.get("consumer"), consumer)));

        Order order = entityManager.createQuery(query)
                .setHint("jakarta.persistence.fetchSize", 1)
                .getResultList()
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với ID: " + orderId));

        // Fetch eager các collection cần thiết
        order.getItems().size();
        order.getFarmer().getUser();
        order.getFarmer().getFarmName();
        order.getFarmer().getFarmAddress();

        return order;
    }
}