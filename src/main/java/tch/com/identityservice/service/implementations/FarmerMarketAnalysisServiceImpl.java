package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tch.com.identityservice.dto.request.farmer.MarketAnalysisFilterRequest;
import tch.com.identityservice.dto.response.farmer.MarketOverviewResponse;
import tch.com.identityservice.dto.response.farmer.MarketReportResponse;
import tch.com.identityservice.dto.response.farmer.MarketTrendResponse;
import tch.com.identityservice.dto.response.farmer.RevenueAnalysisResponse;
import tch.com.identityservice.entity.Farmer;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.entity.OrderItem;
import tch.com.identityservice.entity.Product;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.repository.FarmerRepository;
import tch.com.identityservice.repository.OrderItemRepository;
import tch.com.identityservice.repository.OrderRepository;
import tch.com.identityservice.service.interfaces.FarmerMarketAnalysisService;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FarmerMarketAnalysisServiceImpl implements FarmerMarketAnalysisService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final FarmerRepository farmerRepository;

    @Override
    @Transactional(readOnly = true)
    public MarketOverviewResponse getMarketOverview(User farmer) {
        // Lấy thông tin nông dân
        Farmer farmerEntity = getFarmerFromUser(farmer);

        // Thiết lập khoảng thời gian phân tích (mặc định 1 năm gần nhất)
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusYears(1);

        // Lấy danh sách đơn hàng đã hoàn thành của nông dân
        List<Order> completedOrders = getCompletedOrders(farmerEntity.getId(), startDate, endDate);

        // Tính toán tổng doanh thu
        BigDecimal totalRevenue = calculateTotalRevenue(completedOrders);

        // Tính doanh thu theo các khoảng thời gian
        BigDecimal monthlyRevenue = calculateRevenueInPeriod(completedOrders, endDate.minusMonths(1), endDate);
        BigDecimal weeklyRevenue = calculateRevenueInPeriod(completedOrders, endDate.minusWeeks(1), endDate);
        BigDecimal dailyRevenue = calculateRevenueInPeriod(completedOrders, endDate.minusDays(1), endDate);

        // Tạo biểu đồ doanh thu theo tháng
        Map<String, BigDecimal> monthlyRevenueChart = createMonthlyRevenueChart(completedOrders, 12);
        Map<String, Integer> monthlySalesChart = createMonthlySalesChart(completedOrders, 12);

        // Tính số lượng đơn hàng, sản phẩm
        Integer totalCompletedOrders = completedOrders.size();
        Integer totalProducts = getTotalProducts(farmerEntity.getId());
        Integer totalActiveProducts = getTotalActiveProducts(farmerEntity.getId());

        // Tạo response
        return MarketOverviewResponse.builder()
                .totalRevenue(totalRevenue)
                .monthlyRevenue(monthlyRevenue)
                .weeklyRevenue(weeklyRevenue)
                .dailyRevenue(dailyRevenue)
                .revenueGrowth(calculateRevenueGrowth(completedOrders,
                        getCompletedOrders(farmerEntity.getId(), startDate.minusYears(1), startDate)))
                .monthlyRevenueChart(monthlyRevenueChart)
                .monthlySalesChart(monthlySalesChart)
                .totalCompletedOrders(totalCompletedOrders)
                .totalProducts(totalProducts)
                .totalActiveProducts(totalActiveProducts)
                .topSellingProducts(getTopSellingProducts(completedOrders, 5))
                .topCustomers(getTopCustomers(completedOrders, 5))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public MarketTrendResponse getMarketTrends(User farmer, MarketAnalysisFilterRequest filterRequest) {
        // Lấy thông tin nông dân
        Farmer farmerEntity = getFarmerFromUser(farmer);

        // Thiết lập khoảng thời gian phân tích
        LocalDate endDate = filterRequest.getEndDate() != null ? filterRequest.getEndDate() : LocalDate.now();
        LocalDate startDate = filterRequest.getStartDate() != null ? filterRequest.getStartDate()
                : endDate.minusMonths(3);

        // Lấy danh sách đơn hàng đã hoàn thành của nông dân
        List<Order> completedOrders = getCompletedOrders(
                farmerEntity.getId(),
                startDate.atStartOfDay(),
                endDate.atTime(23, 59, 59));

        // Lấy danh sách đơn hàng của kỳ trước để so sánh
        List<Order> previousOrders = getCompletedOrders(
                farmerEntity.getId(),
                startDate.minusMonths(3).atStartOfDay(),
                startDate.minusDays(1).atTime(23, 59, 59));

        // Tính toán xu hướng sản phẩm
        List<MarketTrendResponse.ProductTrend> topTrendingProducts = getTopTrendingProducts(completedOrders,
                previousOrders, 5);
        List<MarketTrendResponse.ProductTrend> decliningProducts = getDecliningProducts(completedOrders, previousOrders,
                5);

        // Tính toán xu hướng theo mùa
        Map<String, List<MarketTrendResponse.ProductDemand>> seasonalDemand = getSeasonalDemand(completedOrders);

        // Tính toán biến động giá
        Map<String, BigDecimal> priceFluctuation = getPriceFluctuation(completedOrders);

        // Tính toán dự báo thị trường
        Map<String, MarketTrendResponse.MarketForecast> marketForecast = getMarketForecast(completedOrders);

        // Tạo response
        return MarketTrendResponse.builder()
                .startDate(startDate)
                .endDate(endDate)
                .period(filterRequest.getPeriod())
                .topTrendingProducts(topTrendingProducts)
                .decliningProducts(decliningProducts)
                .seasonalDemand(seasonalDemand)
                .priceFluctuation(priceFluctuation)
                .marketForecast(marketForecast)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public RevenueAnalysisResponse getRevenueAnalysis(User farmer, MarketAnalysisFilterRequest filterRequest) {
        // Lấy thông tin nông dân
        Farmer farmerEntity = getFarmerFromUser(farmer);

        // Thiết lập khoảng thời gian phân tích
        LocalDate endDate = filterRequest.getEndDate() != null ? filterRequest.getEndDate() : LocalDate.now();
        LocalDate startDate = filterRequest.getStartDate() != null ? filterRequest.getStartDate()
                : endDate.minusMonths(3);

        // Lấy danh sách đơn hàng đã hoàn thành của nông dân
        List<Order> completedOrders = getCompletedOrders(
                farmerEntity.getId(),
                startDate.atStartOfDay(),
                endDate.atTime(23, 59, 59));

        // Tính toán tổng doanh thu
        BigDecimal totalRevenue = calculateTotalRevenue(completedOrders);

        // Tạo response
        return RevenueAnalysisResponse.builder()
                .startDate(startDate)
                .endDate(endDate)
                .period(filterRequest.getPeriod())
                .totalRevenue(totalRevenue)
                .revenueGrowth(calculateRevenueGrowth(completedOrders,
                        completedOrders.stream()
                                .filter(order -> order.getCreatedAt().isBefore(startDate.atStartOfDay()))
                                .collect(Collectors.toList())))
                .averageOrderValue(completedOrders.isEmpty() ? BigDecimal.ZERO
                        : totalRevenue.divide(new BigDecimal(completedOrders.size()), 2, BigDecimal.ROUND_HALF_UP))
                .totalOrders(completedOrders.size())
                .productRevenues(new ArrayList<>()) // Cần tính toán chi tiết
                .revenueByTime(new HashMap<>()) // Cần tính toán chi tiết
                .ordersByTime(new HashMap<>()) // Cần tính toán chi tiết
                .estimatedProfit(BigDecimal.ZERO) // Cần tính toán nếu có dữ liệu chi phí
                .profitMargin(BigDecimal.ZERO) // Cần tính toán nếu có dữ liệu chi phí
                .revenueByRegion(new HashMap<>()) // Cần tính toán nếu có dữ liệu khu vực
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public MarketReportResponse exportMarketReport(User farmer, MarketAnalysisFilterRequest filterRequest) {
        // Lấy thông tin nông dân
        Farmer farmerEntity = getFarmerFromUser(farmer);

        // Xác định loại báo cáo và định dạng
        String reportFormat = filterRequest.getReportFormat() != null ? filterRequest.getReportFormat() : "pdf";

        // TODO: Thêm logic tạo báo cáo theo định dạng yêu cầu

        // Tạo report ID
        String reportId = UUID.randomUUID().toString();
        String reportName = "market_report_" + LocalDate.now().format(DateTimeFormatter.ISO_DATE) + "." + reportFormat;

        // Tạo URL giả định
        String reportUrl = "/reports/" + farmerEntity.getId() + "/" + reportId + "." + reportFormat;

        // Gửi email nếu được yêu cầu
        boolean sentByEmail = false;
        if (filterRequest.getSendEmail() != null && filterRequest.getSendEmail()) {
            // TODO: Thêm logic gửi email
            sentByEmail = true;
        }

        // Tạo response
        return MarketReportResponse.builder()
                .reportId(reportId)
                .reportName(reportName)
                .reportFormat(reportFormat)
                .reportUrl(reportUrl)
                .fileSize(100000L) // Fake file size
                .generatedAt(LocalDateTime.now())
                .sentByEmail(sentByEmail)
                .emailAddress(farmer.getEmail())
                .reportType("complete") // Giả định báo cáo đầy đủ
                .build();
    }

    // Helper methods
    private Farmer getFarmerFromUser(User farmer) {
        return farmerRepository.findById(farmer.getId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin nông dân"));
    }

    private List<Order> getCompletedOrders(Integer farmerId, LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findByFarmerIdAndStatusWithItems(farmerId, Order.OrderStatus.delivered, startDate,
                endDate);
    }

    private BigDecimal calculateTotalRevenue(List<Order> orders) {
        return orders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateRevenueInPeriod(List<Order> orders, LocalDateTime startDate, LocalDateTime endDate) {
        return orders.stream()
                .filter(order -> order.getCreatedAt().isAfter(startDate) && order.getCreatedAt().isBefore(endDate))
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<String, BigDecimal> createMonthlyRevenueChart(List<Order> orders, int months) {
        Map<String, BigDecimal> revenueChart = new LinkedHashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yyyy");
        LocalDateTime now = LocalDateTime.now();

        // Khởi tạo map với các tháng trước đó
        for (int i = months - 1; i >= 0; i--) {
            LocalDateTime month = now.minusMonths(i);
            String monthKey = month.format(formatter);
            revenueChart.put(monthKey, BigDecimal.ZERO);
        }

        // Tính doanh thu cho từng tháng
        for (Order order : orders) {
            String monthKey = order.getCreatedAt().format(formatter);
            if (revenueChart.containsKey(monthKey)) {
                BigDecimal currentRevenue = revenueChart.get(monthKey);
                revenueChart.put(monthKey, currentRevenue.add(order.getTotalAmount()));
            }
        }

        return revenueChart;
    }

    private Map<String, Integer> createMonthlySalesChart(List<Order> orders, int months) {
        Map<String, Integer> salesChart = new LinkedHashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yyyy");
        LocalDateTime now = LocalDateTime.now();

        // Khởi tạo map với các tháng trước đó
        for (int i = months - 1; i >= 0; i--) {
            LocalDateTime month = now.minusMonths(i);
            String monthKey = month.format(formatter);
            salesChart.put(monthKey, 0);
        }

        // Tính số lượng đơn hàng cho từng tháng
        for (Order order : orders) {
            String monthKey = order.getCreatedAt().format(formatter);
            if (salesChart.containsKey(monthKey)) {
                int currentSales = salesChart.get(monthKey);
                salesChart.put(monthKey, currentSales + 1);
            }
        }

        return salesChart;
    }

    private List<MarketOverviewResponse.TopSellingProduct> getTopSellingProducts(List<Order> orders, int limit) {
        Map<Integer, MarketOverviewResponse.TopSellingProduct> productMap = new HashMap<>();

        for (Order order : orders) {
            for (OrderItem item : order.getItems()) {
                Product product = item.getProduct();
                MarketOverviewResponse.TopSellingProduct topProduct = productMap.computeIfAbsent(
                        product.getId(),
                        k -> MarketOverviewResponse.TopSellingProduct.builder()
                                .productId(product.getId())
                                .productName(product.getName())
                                .imageUrl(getFirstProductImageUrl(product))
                                .soldQuantity(0)
                                .revenue(BigDecimal.ZERO)
                                .growthRate(BigDecimal.ZERO)
                                .build());

                topProduct.setSoldQuantity(topProduct.getSoldQuantity() + item.getQuantity());
                topProduct.setRevenue(
                        topProduct.getRevenue().add(item.getPrice().multiply(new BigDecimal(item.getQuantity()))));
            }
        }

        return productMap.values().stream()
                .sorted(Comparator.comparing(MarketOverviewResponse.TopSellingProduct::getRevenue).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    private List<MarketOverviewResponse.TopCustomer> getTopCustomers(List<Order> orders, int limit) {
        Map<Integer, MarketOverviewResponse.TopCustomer> customerMap = new HashMap<>();

        for (Order order : orders) {
            User customer = order.getConsumer();
            MarketOverviewResponse.TopCustomer topCustomer = customerMap.computeIfAbsent(
                    customer.getId(),
                    k -> MarketOverviewResponse.TopCustomer.builder()
                            .customerId(customer.getId())
                            .customerName(customer.getFullName())
                            .ordersCount(0)
                            .totalSpent(BigDecimal.ZERO)
                            .build());

            topCustomer.setOrdersCount(topCustomer.getOrdersCount() + 1);
            topCustomer.setTotalSpent(topCustomer.getTotalSpent().add(order.getTotalAmount()));
        }

        return customerMap.values().stream()
                .sorted(Comparator.comparing(MarketOverviewResponse.TopCustomer::getTotalSpent).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    private String getFirstProductImageUrl(Product product) {
        return product.getImages().stream()
                .findFirst()
                .map(image -> image.getImageUrl())
                .orElse(null);
    }

    private BigDecimal calculateRevenueGrowth(List<Order> currentOrders, List<Order> previousOrders) {
        BigDecimal currentRevenue = calculateTotalRevenue(currentOrders);
        BigDecimal previousRevenue = calculateTotalRevenue(previousOrders);

        if (previousRevenue.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return currentRevenue.subtract(previousRevenue)
                .divide(previousRevenue, 4, BigDecimal.ROUND_HALF_UP)
                .multiply(new BigDecimal("100"));
    }

    private Integer getTotalProducts(Integer farmerId) {
        return orderItemRepository.findByOrder_FarmerId(farmerId).stream()
                .map(item -> item.getProduct().getId())
                .collect(Collectors.toSet())
                .size();
    }

    private Integer getTotalActiveProducts(Integer farmerId) {
        return orderItemRepository.findByOrder_FarmerId(farmerId).stream()
                .map(item -> item.getProduct())
                .filter(product -> product.getSellStatus() == Product.SellStatus.approved)
                .map(product -> product.getId())
                .collect(Collectors.toSet())
                .size();
    }

    private List<MarketTrendResponse.ProductTrend> getTopTrendingProducts(List<Order> currentOrders,
            List<Order> previousOrders, int limit) {
        Map<Integer, MarketTrendResponse.ProductTrend> productMap = new HashMap<>();

        // Tính toán doanh thu và số lượng bán cho kỳ hiện tại
        for (Order order : currentOrders) {
            for (OrderItem item : order.getItems()) {
                Product product = item.getProduct();
                MarketTrendResponse.ProductTrend trend = productMap.computeIfAbsent(
                        product.getId(),
                        k -> MarketTrendResponse.ProductTrend.builder()
                                .productId(product.getId())
                                .productName(product.getName())
                                .imageUrl(getFirstProductImageUrl(product))
                                .soldQuantity(0)
                                .revenue(BigDecimal.ZERO)
                                .growthRate(BigDecimal.ZERO)
                                .priceHistory(new ArrayList<>())
                                .build());

                trend.setSoldQuantity(trend.getSoldQuantity() + item.getQuantity());
                trend.setRevenue(trend.getRevenue().add(item.getPrice().multiply(new BigDecimal(item.getQuantity()))));
                trend.getPriceHistory().add(new MarketTrendResponse.PricePoint(
                        order.getCreatedAt().format(DateTimeFormatter.ISO_DATE),
                        item.getPrice()));
            }
        }

        // Tính toán doanh thu cho kỳ trước
        Map<Integer, BigDecimal> previousRevenue = new HashMap<>();
        for (Order order : previousOrders) {
            for (OrderItem item : order.getItems()) {
                Product product = item.getProduct();
                previousRevenue.merge(product.getId(),
                        item.getPrice().multiply(new BigDecimal(item.getQuantity())),
                        BigDecimal::add);
            }
        }

        // Tính toán tỷ lệ tăng trưởng
        for (MarketTrendResponse.ProductTrend trend : productMap.values()) {
            BigDecimal prevRevenue = previousRevenue.getOrDefault(trend.getProductId(), BigDecimal.ZERO);
            if (prevRevenue.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal growth = trend.getRevenue().subtract(prevRevenue)
                        .divide(prevRevenue, 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(new BigDecimal("100"));
                trend.setGrowthRate(growth);
            }
        }

        return productMap.values().stream()
                .sorted(Comparator.comparing(MarketTrendResponse.ProductTrend::getGrowthRate).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    private List<MarketTrendResponse.ProductTrend> getDecliningProducts(List<Order> currentOrders,
            List<Order> previousOrders, int limit) {
        List<MarketTrendResponse.ProductTrend> allProducts = getTopTrendingProducts(currentOrders, previousOrders,
                Integer.MAX_VALUE);
        return allProducts.stream()
                .filter(product -> product.getGrowthRate().compareTo(BigDecimal.ZERO) < 0)
                .sorted(Comparator.comparing(MarketTrendResponse.ProductTrend::getGrowthRate))
                .limit(limit)
                .collect(Collectors.toList());
    }

    private Map<String, List<MarketTrendResponse.ProductDemand>> getSeasonalDemand(List<Order> orders) {
        Map<String, List<MarketTrendResponse.ProductDemand>> seasonalDemand = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        // Nhóm đơn hàng theo tháng
        Map<String, List<Order>> ordersByMonth = orders.stream()
                .collect(Collectors.groupingBy(order -> order.getCreatedAt().format(formatter)));

        // Tính toán nhu cầu theo sản phẩm cho từng tháng
        for (Map.Entry<String, List<Order>> entry : ordersByMonth.entrySet()) {
            String month = entry.getKey();
            List<Order> monthOrders = entry.getValue();

            Map<Integer, MarketTrendResponse.ProductDemand> productDemand = new HashMap<>();
            for (Order order : monthOrders) {
                for (OrderItem item : order.getItems()) {
                    Product product = item.getProduct();
                    MarketTrendResponse.ProductDemand demand = productDemand.computeIfAbsent(
                            product.getId(),
                            k -> MarketTrendResponse.ProductDemand.builder()
                                    .productId(product.getId())
                                    .productName(product.getName())
                                    .demandQuantity(0)
                                    .averagePrice(BigDecimal.ZERO)
                                    .build());

                    demand.setDemandQuantity(demand.getDemandQuantity() + item.getQuantity());
                    demand.setAveragePrice(demand.getAveragePrice().add(item.getPrice()));
                }
            }

            // Tính giá trung bình
            for (MarketTrendResponse.ProductDemand demand : productDemand.values()) {
                if (demand.getDemandQuantity() > 0) {
                    demand.setAveragePrice(demand.getAveragePrice()
                            .divide(new BigDecimal(demand.getDemandQuantity()), 2, BigDecimal.ROUND_HALF_UP));
                }
            }

            seasonalDemand.put(month, new ArrayList<>(productDemand.values()));
        }

        return seasonalDemand;
    }

    private Map<String, BigDecimal> getPriceFluctuation(List<Order> orders) {
        Map<String, BigDecimal> priceFluctuation = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        // Nhóm đơn hàng theo tháng
        Map<String, List<Order>> ordersByMonth = orders.stream()
                .collect(Collectors.groupingBy(order -> order.getCreatedAt().format(formatter)));

        // Tính giá trung bình cho từng tháng
        for (Map.Entry<String, List<Order>> entry : ordersByMonth.entrySet()) {
            String month = entry.getKey();
            List<Order> monthOrders = entry.getValue();

            BigDecimal totalPrice = BigDecimal.ZERO;
            int totalQuantity = 0;

            for (Order order : monthOrders) {
                for (OrderItem item : order.getItems()) {
                    totalPrice = totalPrice.add(item.getPrice().multiply(new BigDecimal(item.getQuantity())));
                    totalQuantity += item.getQuantity();
                }
            }

            if (totalQuantity > 0) {
                priceFluctuation.put(month,
                        totalPrice.divide(new BigDecimal(totalQuantity), 2, BigDecimal.ROUND_HALF_UP));
            }
        }

        return priceFluctuation;
    }

    private Map<String, MarketTrendResponse.MarketForecast> getMarketForecast(List<Order> orders) {
        Map<String, MarketTrendResponse.MarketForecast> forecast = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");

        // Nhóm đơn hàng theo tháng
        Map<String, List<Order>> ordersByMonth = orders.stream()
                .collect(Collectors.groupingBy(order -> order.getCreatedAt().format(formatter)));

        // Tính toán dự báo cho từng sản phẩm
        Map<Integer, List<BigDecimal>> productRevenueHistory = new HashMap<>();
        for (Map.Entry<String, List<Order>> entry : ordersByMonth.entrySet()) {
            String month = entry.getKey();
            List<Order> monthOrders = entry.getValue();

            for (Order order : monthOrders) {
                for (OrderItem item : order.getItems()) {
                    Product product = item.getProduct();
                    productRevenueHistory.computeIfAbsent(product.getId(), k -> new ArrayList<>())
                            .add(item.getPrice().multiply(new BigDecimal(item.getQuantity())));
                }
            }
        }

        // Tính toán dự báo đơn giản dựa trên trung bình động
        for (Map.Entry<Integer, List<BigDecimal>> entry : productRevenueHistory.entrySet()) {
            Integer productId = entry.getKey();
            List<BigDecimal> revenueHistory = entry.getValue();

            if (revenueHistory.size() >= 3) {
                BigDecimal lastMonthRevenue = revenueHistory.get(revenueHistory.size() - 1);
                BigDecimal previousMonthRevenue = revenueHistory.get(revenueHistory.size() - 2);
                BigDecimal twoMonthsAgoRevenue = revenueHistory.get(revenueHistory.size() - 3);

                // Tính trung bình động 3 tháng
                BigDecimal movingAverage = lastMonthRevenue.add(previousMonthRevenue).add(twoMonthsAgoRevenue)
                        .divide(new BigDecimal("3"), 2, BigDecimal.ROUND_HALF_UP);

                // Tính tỷ lệ tăng trưởng
                BigDecimal growthRate = lastMonthRevenue.subtract(previousMonthRevenue)
                        .divide(previousMonthRevenue, 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(new BigDecimal("100"));

                // Dự báo cho tháng tiếp theo
                BigDecimal forecastRevenue = movingAverage.multiply(
                        BigDecimal.ONE.add(growthRate.divide(new BigDecimal("100"), 4, BigDecimal.ROUND_HALF_UP)));

                // Lấy thông tin sản phẩm
                Product product = orders.stream()
                        .flatMap(order -> order.getItems().stream())
                        .map(OrderItem::getProduct)
                        .filter(p -> p.getId().equals(productId))
                        .findFirst()
                        .orElse(null);

                if (product != null) {
                    forecast.put(productId.toString(), MarketTrendResponse.MarketForecast.builder()
                            .productName(product.getName())
                            .predictedDemand(forecastRevenue)
                            .predictedPrice(product.getPrice())
                            .recommendation(
                                    growthRate.compareTo(BigDecimal.ZERO) > 0 ? "Tăng sản xuất" : "Giảm sản xuất")
                            .build());
                }
            }
        }

        return forecast;
    }

    private String getProductCategory(Integer productId) {
        // TODO: Implement lấy danh mục sản phẩm từ repository
        return "Chưa phân loại";
    }

    private Double calculateConfidence(List<BigDecimal> revenueHistory) {
        if (revenueHistory.size() < 3) {
            return 0.0;
        }

        // Tính độ lệch chuẩn
        BigDecimal mean = revenueHistory.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(revenueHistory.size()), 4, BigDecimal.ROUND_HALF_UP);

        BigDecimal variance = revenueHistory.stream()
                .map(revenue -> revenue.subtract(mean).pow(2))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(revenueHistory.size()), 4, BigDecimal.ROUND_HALF_UP);

        double standardDeviation = Math.sqrt(variance.doubleValue());

        // Tính hệ số biến thiên
        double coefficientOfVariation = standardDeviation / mean.doubleValue();

        // Chuyển đổi thành độ tin cậy (0-100)
        return Math.max(0, Math.min(100, 100 * (1 - coefficientOfVariation)));
    }
}