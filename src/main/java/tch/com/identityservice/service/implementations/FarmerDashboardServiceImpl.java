package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.dto.response.farmer.FarmerDashboardResponse;
import tch.com.identityservice.entity.Farmer;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.repository.FarmerRepository;
import tch.com.identityservice.repository.OrderRepository;
import tch.com.identityservice.repository.ProductRepository;
import tch.com.identityservice.service.interfaces.FarmerDashboardService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
public class FarmerDashboardServiceImpl implements FarmerDashboardService {

    FarmerRepository farmerRepository;
    OrderRepository orderRepository;
    ProductRepository productRepository;

    @Override
    @Transactional(readOnly = true)
    public FarmerDashboardResponse getDashboardSummary(String username) {
        // Lấy thông tin farmer từ username
        Farmer farmer = farmerRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy farmer"));

        // Lấy thời gian hiện tại và tháng trước
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime lastMonth = now.minusMonths(1);

        // Lấy tổng doanh thu
        BigDecimal totalRevenue = orderRepository.findByFarmerIdAndStatus(farmer.getId(), Order.OrderStatus.delivered)
                .stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Lấy tổng số đơn hàng
        Integer totalOrders = orderRepository.countByFarmerId(farmer.getId()).intValue();

        // Lấy tổng số sản phẩm
        Integer totalProducts = productRepository.countByFarmer(farmer).intValue();

        // Lấy tổng số khách hàng (số lượng người dùng đã mua hàng)
        Integer totalCustomers = orderRepository.findByFarmer(farmer)
                .stream()
                .map(Order::getConsumer)
                .distinct()
                .collect(Collectors.toList())
                .size();

        // Lấy danh sách đơn hàng gần đây
        List<FarmerDashboardResponse.RecentOrderDTO> recentOrders = orderRepository.findByFarmer(farmer)
                .stream()
                .limit(5)
                .map(order -> FarmerDashboardResponse.RecentOrderDTO.builder()
                        .orderId(order.getId().toString())
                        .customerName(order.getConsumer().getFullName())
                        .totalAmount(order.getTotalAmount())
                        .status(order.getStatus().name())
                        .createdAt(order.getCreatedAt().format(DateTimeFormatter.ISO_DATE))
                        .build())
                .collect(Collectors.toList());

        // Lấy danh sách sản phẩm bán chạy
        List<FarmerDashboardResponse.TopProductDTO> topProducts = productRepository.findByFarmer(farmer)
                .stream()
                .map(product -> {
                    // Lấy số lượng bán và doanh thu từ OrderItem
                    var orderItems = orderRepository
                            .findByFarmerIdAndStatus(farmer.getId(), Order.OrderStatus.delivered)
                            .stream()
                            .flatMap(order -> order.getItems().stream())
                            .filter(item -> item.getProduct().getId().equals(product.getId()))
                            .collect(Collectors.toList());

                    Integer quantitySold = orderItems.stream()
                            .mapToInt(item -> item.getQuantity())
                            .sum();

                    BigDecimal revenue = orderItems.stream()
                            .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    return FarmerDashboardResponse.TopProductDTO.builder()
                            .productId(product.getId().toString())
                            .productName(product.getName())
                            .quantitySold(quantitySold)
                            .revenue(revenue)
                            .build();
                })
                .sorted((p1, p2) -> p2.getQuantitySold().compareTo(p1.getQuantitySold()))
                .limit(5)
                .collect(Collectors.toList());

        // Lấy doanh thu theo tháng
        List<FarmerDashboardResponse.RevenueByMonthDTO> revenueByMonth = orderRepository
                .findByFarmerIdAndStatus(farmer.getId(), Order.OrderStatus.delivered)
                .stream()
                .collect(Collectors.groupingBy(
                        order -> order.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM")),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Order::getTotalAmount,
                                BigDecimal::add)))
                .entrySet()
                .stream()
                .map(entry -> FarmerDashboardResponse.RevenueByMonthDTO.builder()
                        .month(entry.getKey())
                        .revenue(entry.getValue())
                        .build())
                .sorted((m1, m2) -> m2.getMonth().compareTo(m1.getMonth()))
                .limit(6)
                .collect(Collectors.toList());

        return FarmerDashboardResponse.builder()
                .totalRevenue(totalRevenue)
                .totalOrders(totalOrders)
                .totalProducts(totalProducts)
                .totalCustomers(totalCustomers)
                .recentOrders(recentOrders)
                .topProducts(topProducts)
                .revenueByMonth(revenueByMonth)
                .build();
    }
}