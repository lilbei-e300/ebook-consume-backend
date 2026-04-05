package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tch.com.identityservice.dto.request.admin.MonitoringFilterRequest;
import tch.com.identityservice.dto.response.admin.*;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.entity.Product;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.repository.*;
import tch.com.identityservice.service.interfaces.AdminMonitoringService;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
@Slf4j
public class AdminMonitoringServiceImpl implements AdminMonitoringService {

        UserRepository userRepository;
        ProductRepository productRepository;
        OrderRepository orderRepository;
        SystemLogRepository systemLogRepository;

        @Override
        public DashboardSummaryResponse getDashboardSummary() {
                DashboardSummaryResponse response = new DashboardSummaryResponse();

                LocalDateTime now = LocalDateTime.now();
                LocalDateTime lastMonth = now.minusMonths(1);

                try {
                        DashboardSummaryResponse.SalesSummary salesSummary = getSalesSummaryData(now, lastMonth);
                        response.setSalesSummary(salesSummary);
                        DashboardSummaryResponse.UserSummary userSummary = getUserSummaryData(now, lastMonth);
                        response.setUserSummary(userSummary);
                        DashboardSummaryResponse.ProductSummary productSummary = getProductSummaryData();
                        response.setProductSummary(productSummary);
                        List<DashboardSummaryResponse.AlertInfo> alerts = getAlertInfoData();
                        response.setAlerts(alerts);

                        return response;
                } catch (Exception e) {
                        log.error("Error getting dashboard summary", e);
                        return DashboardSummaryResponse.builder().build();
                }
        }

        @Override
        public SalesReportResponse getSalesReport(MonitoringFilterRequest filter) {
                LocalDate startDate = filter.getStartDate() != null ? filter.getStartDate()
                                : LocalDate.now().minusMonths(1);
                LocalDate endDate = filter.getEndDate() != null ? filter.getEndDate() : LocalDate.now();

                try {
                        SalesReportResponse response = new SalesReportResponse();

                        BigDecimal totalRevenue = BigDecimal.valueOf(1500000);
                        Long totalOrders = 150L;
                        Long totalProductsSold = 450L;
                        BigDecimal averageOrderValue = totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2,
                                        RoundingMode.HALF_UP);

                        response.setTotalRevenue(totalRevenue);
                        response.setTotalOrders(totalOrders);
                        response.setTotalProductsSold(totalProductsSold);
                        response.setAverageOrderValue(averageOrderValue);

                        List<SalesReportResponse.TimeSeriesData> timeSeriesData = generateSalesTimeSeriesData(startDate,
                                        endDate,
                                        filter.getPeriod());
                        response.setTimeSeriesData(timeSeriesData);

                        List<SalesReportResponse.RegionData> regionData = generateSalesRegionData();
                        response.setRegionData(regionData);

                        return response;
                } catch (Exception e) {
                        log.error("Error getting sales report", e);
                        return SalesReportResponse.builder().build();
                }
        }

        @Override
        public OrderReportResponse getOrderReport(MonitoringFilterRequest filter) {
                LocalDate startDate = filter.getStartDate() != null ? filter.getStartDate()
                                : LocalDate.now().minusMonths(1);
                LocalDate endDate = filter.getEndDate() != null ? filter.getEndDate() : LocalDate.now();

                try {
                        OrderReportResponse response = new OrderReportResponse();

                        Long totalOrders = 150L;
                        Long completedOrders = 120L;
                        Long processingOrders = 20L;
                        Long cancelledOrders = 10L;

                        Double completionRate = (completedOrders.doubleValue() / totalOrders.doubleValue()) * 100;
                        Double cancellationRate = (cancelledOrders.doubleValue() / totalOrders.doubleValue()) * 100;

                        response.setTotalOrders(totalOrders);
                        response.setCompletedOrders(completedOrders);
                        response.setProcessingOrders(processingOrders);
                        response.setCancelledOrders(cancelledOrders);
                        response.setCompletionRate(completionRate);
                        response.setCancellationRate(cancellationRate);

                        List<OrderReportResponse.TimeSeriesData> timeSeriesData = generateOrderTimeSeriesData(startDate,
                                        endDate,
                                        filter.getPeriod());
                        response.setTimeSeriesData(timeSeriesData);

                        List<OrderReportResponse.StatusData> statusData = generateOrderStatusData();
                        response.setStatusData(statusData);

                        return response;
                } catch (Exception e) {
                        log.error("Error getting order report", e);
                        return OrderReportResponse.builder().build();
                }
        }

        @Override
        public MarketTrendResponse getMarketTrend(MonitoringFilterRequest filter) {
                LocalDate startDate = filter.getStartDate() != null ? filter.getStartDate()
                                : LocalDate.now().minusMonths(1);
                LocalDate endDate = filter.getEndDate() != null ? filter.getEndDate() : LocalDate.now();

                try {
                        MarketTrendResponse response = new MarketTrendResponse();

                        List<MarketTrendResponse.TopProductData> topProducts = generateTopProductsData();
                        response.setTopProducts(topProducts);

                        List<MarketTrendResponse.SeasonalTrendData> seasonalTrends = generateSeasonalTrendsData();
                        response.setSeasonalTrends(seasonalTrends);

                        List<MarketTrendResponse.CategoryTrendData> categoryTrends = generateCategoryTrendsData();
                        response.setCategoryTrends(categoryTrends);

                        List<MarketTrendResponse.ForecastData> forecasts = generateForecastData();
                        response.setForecasts(forecasts);

                        return response;
                } catch (Exception e) {
                        log.error("Error getting market trend report", e);
                        return MarketTrendResponse.builder().build();
                }
        }

        @Override
        public SystemPerformanceResponse getSystemPerformance(MonitoringFilterRequest filter) {
                LocalDate startDate = filter.getStartDate() != null ? filter.getStartDate()
                                : LocalDate.now().minusMonths(1);
                LocalDate endDate = filter.getEndDate() != null ? filter.getEndDate() : LocalDate.now();

                try {
                        SystemPerformanceResponse response = new SystemPerformanceResponse();

                        Double averageResponseTime = 150.0; // ms
                        Double errorRate = 1.2; // %
                        Double cpuUsage = 45.0; // %
                        Double memoryUsage = 60.0; // %
                        Long activeUsers = 120L;
                        Long activeSessions = 180L;

                        response.setAverageResponseTime(averageResponseTime);
                        response.setErrorRate(errorRate);
                        response.setCpuUsage(cpuUsage);
                        response.setMemoryUsage(memoryUsage);
                        response.setActiveUsers(activeUsers);
                        response.setActiveSessions(activeSessions);

                        List<SystemPerformanceResponse.TimeSeriesData> timeSeriesData = generatePerformanceTimeSeriesData();
                        response.setTimeSeriesData(timeSeriesData);

                        List<SystemPerformanceResponse.ErrorData> errorStatistics = generateErrorStatisticsData();
                        response.setErrorStatistics(errorStatistics);

                        return response;
                } catch (Exception e) {
                        log.error("Error getting system performance report", e);
                        return SystemPerformanceResponse.builder().build();
                }
        }

        @Override
        public boolean exportSalesReport(MonitoringFilterRequest filter, String format, OutputStream outputStream) {
                try {
                        SalesReportResponse report = getSalesReport(filter);

                        return true;
                } catch (Exception e) {
                        log.error("Error exporting sales report", e);
                        return false;
                }
        }

        @Override
        public boolean exportOrderReport(MonitoringFilterRequest filter, String format, OutputStream outputStream) {
                try {
                        OrderReportResponse report = getOrderReport(filter);

                        return true;
                } catch (Exception e) {
                        log.error("Error exporting order report", e);
                        return false;
                }
        }

        @Override
        public boolean exportMarketTrendReport(MonitoringFilterRequest filter, String format,
                        OutputStream outputStream) {
                try {
                        MarketTrendResponse report = getMarketTrend(filter);

                        return true;
                } catch (Exception e) {
                        log.error("Error exporting market trend report", e);
                        return false;
                }
        }

        @Override
        public String exportSalesReport(MonitoringFilterRequest filter, String format) {
                try {
                        SalesReportResponse report = getSalesReport(filter);

                        String fileName = "sales_report_"
                                        + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                                        + "." + format.toLowerCase();

                        String fileUrl = "/api/v1/admin/monitoring/download/" + fileName;

                        return fileUrl;
                } catch (Exception e) {
                        log.error("Error exporting sales report", e);
                        throw new RuntimeException("Không thể xuất báo cáo doanh số");
                }
        }

        @Override
        public String exportOrderReport(MonitoringFilterRequest filter, String format) {
                try {
                        OrderReportResponse report = getOrderReport(filter);

                        String fileName = "order_report_"
                                        + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                                        + "." + format.toLowerCase();

                        String fileUrl = "/api/v1/admin/monitoring/download/" + fileName;
                        return fileUrl;
                } catch (Exception e) {
                        log.error("Error exporting order report", e);
                        throw new RuntimeException("Không thể xuất báo cáo đơn hàng");
                }
        }

        @Override
        public String exportMarketTrendReport(MonitoringFilterRequest filter, String format) {
                try {
                        MarketTrendResponse report = getMarketTrend(filter);

                        String fileName = "market_trend_report_"
                                        + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                                        + "." + format.toLowerCase();

                        String fileUrl = "/api/v1/admin/monitoring/download/" + fileName;

                        return fileUrl;
                } catch (Exception e) {
                        log.error("Error exporting market trend report", e);
                        throw new RuntimeException("Không thể xuất báo cáo xu hướng thị trường");
                }
        }

        // Helper methods for generating sample data

        private DashboardSummaryResponse.SalesSummary getSalesSummaryData(LocalDateTime now, LocalDateTime lastMonth) {
                BigDecimal currentRevenue = orderRepository.findByDateRange(lastMonth, now).stream()
                                .map(Order::getTotalAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal lastMonthRevenue = orderRepository.findByDateRange(lastMonth.minusMonths(1), lastMonth)
                                .stream()
                                .map(Order::getTotalAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                Double revenueGrowth = lastMonthRevenue.compareTo(BigDecimal.ZERO) == 0 ? 0.0
                                : ((currentRevenue.subtract(lastMonthRevenue)).doubleValue()
                                                / lastMonthRevenue.doubleValue()) * 100;

                Long currentOrders = orderRepository.findByDateRange(lastMonth, now).stream()
                                .count();

                Long lastMonthOrders = orderRepository.findByDateRange(lastMonth.minusMonths(1), lastMonth).stream()
                                .count();

                Double orderGrowth = lastMonthOrders == 0 ? 0.0
                                : ((currentOrders - lastMonthOrders) * 100.0) / lastMonthOrders;

                BigDecimal averageOrderValue = currentOrders == 0 ? BigDecimal.ZERO
                                : currentRevenue.divide(BigDecimal.valueOf(currentOrders), 2, RoundingMode.HALF_UP);

                return DashboardSummaryResponse.SalesSummary.builder()
                                .totalRevenue(currentRevenue)
                                .revenueGrowth(revenueGrowth)
                                .totalOrders(currentOrders)
                                .orderGrowth(orderGrowth)
                                .averageOrderValue(averageOrderValue)
                                .build();
        }

        private DashboardSummaryResponse.UserSummary getUserSummaryData(LocalDateTime now, LocalDateTime lastMonth) {
                Long totalUsers = userRepository.count();

                Long newUsers = userRepository.countByCreatedAtBetween(lastMonth, now);

                Long activeUsers = userRepository.countByLastLoginBetween(now.minusDays(30), now);

                Long farmerCount = userRepository.countByRole(User.UserRole.farmer);
                Long consumerCount = userRepository.countByRole(User.UserRole.consumer);
                Long transporterCount = userRepository.countByRole(User.UserRole.transporter);

                return DashboardSummaryResponse.UserSummary.builder()
                                .totalUsers(totalUsers)
                                .newUsers(newUsers)
                                .activeUsers(activeUsers)
                                .farmerCount(farmerCount)
                                .consumerCount(consumerCount)
                                .transporterCount(transporterCount)
                                .build();
        }

        private DashboardSummaryResponse.ProductSummary getProductSummaryData() {
                Long totalProducts = productRepository.count();

                Long newProducts = productRepository.countByCreatedAtBetween(
                                LocalDateTime.now().minusDays(30),
                                LocalDateTime.now());

                Long pendingProducts = productRepository.countByStatus(Product.SellStatus.pending);
                Long approvedProducts = productRepository.countByStatus(Product.SellStatus.approved);
                Long rejectedProducts = productRepository.countByStatus(Product.SellStatus.rejected);

                return DashboardSummaryResponse.ProductSummary.builder()
                                .totalProducts(totalProducts)
                                .newProducts(newProducts)
                                .pendingProducts(pendingProducts)
                                .approvedProducts(approvedProducts)
                                .rejectedProducts(rejectedProducts)
                                .build();
        }

        private List<DashboardSummaryResponse.AlertInfo> getAlertInfoData() {
                List<DashboardSummaryResponse.AlertInfo> alerts = new ArrayList<>();

                Long pendingProducts = productRepository.countByStatus(Product.SellStatus.pending);
                if (pendingProducts > 0) {
                        alerts.add(DashboardSummaryResponse.AlertInfo.builder()
                                        .type("info")
                                        .message("Có " + pendingProducts + " sản phẩm mới đang chờ duyệt")
                                        .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                                        .priority("medium")
                                        .build());
                }

                LocalDateTime now = LocalDateTime.now();
                LocalDateTime lastWeek = now.minusWeeks(1);
                LocalDateTime twoWeeksAgo = lastWeek.minusWeeks(1);

                BigDecimal currentWeekRevenue = orderRepository.findByDateRange(lastWeek, now).stream()
                                .filter(order -> order.getStatus() == Order.OrderStatus.delivered)
                                .map(Order::getTotalAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal lastWeekRevenue = orderRepository.findByDateRange(twoWeeksAgo, lastWeek).stream()
                                .filter(order -> order.getStatus() == Order.OrderStatus.delivered)
                                .map(Order::getTotalAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                if (lastWeekRevenue.compareTo(BigDecimal.ZERO) > 0) {
                        Double growthRate = ((currentWeekRevenue.subtract(lastWeekRevenue)).doubleValue() /
                                        lastWeekRevenue.doubleValue()) * 100;

                        if (growthRate < 0) {
                                alerts.add(DashboardSummaryResponse.AlertInfo.builder()
                                                .type("warning")
                                                .message("Doanh số giảm " + String.format("%.1f", Math.abs(growthRate))
                                                                +
                                                                "% so với tuần trước")
                                                .timestamp(LocalDateTime.now()
                                                                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                                                .priority("high")
                                                .build());
                        }
                }

                return alerts;
        }

        private List<SalesReportResponse.TimeSeriesData> generateSalesTimeSeriesData(LocalDate startDate,
                        LocalDate endDate,
                        String period) {
                List<SalesReportResponse.TimeSeriesData> data = new ArrayList<>();

                Random random = new Random();
                LocalDate currentDate = startDate;

                while (!currentDate.isAfter(endDate)) {
                        BigDecimal revenue = BigDecimal.valueOf(100000 + random.nextInt(100000));
                        Long orderCount = 10L + random.nextInt(20);

                        data.add(SalesReportResponse.TimeSeriesData.builder()
                                        .label(currentDate.toString())
                                        .revenue(revenue)
                                        .orderCount(orderCount)
                                        .build());

                        currentDate = currentDate.plusDays(1);
                }

                return data;
        }

        private List<SalesReportResponse.RegionData> generateSalesRegionData() {
                List<SalesReportResponse.RegionData> data = new ArrayList<>();

                // Tạo dữ liệu cho các vùng miền
                data.add(SalesReportResponse.RegionData.builder()
                                .region("Miền Bắc")
                                .revenue(BigDecimal.valueOf(500000))
                                .orderCount(50L)
                                .build());

                data.add(SalesReportResponse.RegionData.builder()
                                .region("Miền Trung")
                                .revenue(BigDecimal.valueOf(300000))
                                .orderCount(30L)
                                .build());

                data.add(SalesReportResponse.RegionData.builder()
                                .region("Miền Nam")
                                .revenue(BigDecimal.valueOf(700000))
                                .orderCount(70L)
                                .build());

                return data;
        }

        private List<OrderReportResponse.TimeSeriesData> generateOrderTimeSeriesData(LocalDate startDate,
                        LocalDate endDate,
                        String period) {
                List<OrderReportResponse.TimeSeriesData> data = new ArrayList<>();

                // Tạo dữ liệu mẫu cho 7 ngày
                Random random = new Random();
                LocalDate currentDate = startDate;

                while (!currentDate.isAfter(endDate)) {
                        Long orderCount = 10L + random.nextInt(20);
                        Long completedCount = (long) Math.round(orderCount * 0.8); // 80% hoàn thành
                        Long cancelledCount = (long) Math.round(orderCount * 0.1); // 10% hủy

                        data.add(OrderReportResponse.TimeSeriesData.builder()
                                        .label(currentDate.toString())
                                        .orderCount(orderCount)
                                        .completedCount(completedCount)
                                        .cancelledCount(cancelledCount)
                                        .build());

                        currentDate = currentDate.plusDays(1);
                }

                return data;
        }

        private List<OrderReportResponse.StatusData> generateOrderStatusData() {
                List<OrderReportResponse.StatusData> data = new ArrayList<>();

                // Tính tỷ lệ
                Long total = 150L;
                Long completed = 120L;
                Long processing = 20L;
                Long cancelled = 10L;

                data.add(OrderReportResponse.StatusData.builder()
                                .status("Hoàn thành")
                                .count(completed)
                                .percentage((completed.doubleValue() / total) * 100)
                                .build());

                data.add(OrderReportResponse.StatusData.builder()
                                .status("Đang xử lý")
                                .count(processing)
                                .percentage((processing.doubleValue() / total) * 100)
                                .build());

                data.add(OrderReportResponse.StatusData.builder()
                                .status("Đã hủy")
                                .count(cancelled)
                                .percentage((cancelled.doubleValue() / total) * 100)
                                .build());

                return data;
        }

        private List<MarketTrendResponse.TopProductData> generateTopProductsData() {
                List<MarketTrendResponse.TopProductData> data = new ArrayList<>();

                // Tạo dữ liệu mẫu
                data.add(MarketTrendResponse.TopProductData.builder()
                                .productId(1)
                                .productName("Cà rốt hữu cơ Đà Lạt")
                                .quantitySold(100L)
                                .revenue(BigDecimal.valueOf(200000))
                                .growthRate(15.5)
                                .category("Rau củ")
                                .build());

                data.add(MarketTrendResponse.TopProductData.builder()
                                .productId(2)
                                .productName("Cà chua Đà Lạt")
                                .quantitySold(90L)
                                .revenue(BigDecimal.valueOf(180000))
                                .growthRate(12.0)
                                .category("Rau củ")
                                .build());

                data.add(MarketTrendResponse.TopProductData.builder()
                                .productId(3)
                                .productName("Cam Hà Tĩnh")
                                .quantitySold(80L)
                                .revenue(BigDecimal.valueOf(160000))
                                .growthRate(8.5)
                                .category("Trái cây")
                                .build());

                return data;
        }

        private List<MarketTrendResponse.SeasonalTrendData> generateSeasonalTrendsData() {
                List<MarketTrendResponse.SeasonalTrendData> data = new ArrayList<>();

                // Tạo dữ liệu mẫu
                data.add(MarketTrendResponse.SeasonalTrendData.builder()
                                .period("Quý 1")
                                .popularCategory("Trái cây")
                                .quantitySold(800L)
                                .revenue(BigDecimal.valueOf(1600000))
                                .build());

                data.add(MarketTrendResponse.SeasonalTrendData.builder()
                                .period("Quý 2")
                                .popularCategory("Rau củ")
                                .quantitySold(1000L)
                                .revenue(BigDecimal.valueOf(2000000))
                                .build());

                data.add(MarketTrendResponse.SeasonalTrendData.builder()
                                .period("Quý 3")
                                .popularCategory("Ngũ cốc")
                                .quantitySold(600L)
                                .revenue(BigDecimal.valueOf(1200000))
                                .build());

                data.add(MarketTrendResponse.SeasonalTrendData.builder()
                                .period("Quý 4")
                                .popularCategory("Trái cây")
                                .quantitySold(900L)
                                .revenue(BigDecimal.valueOf(1800000))
                                .build());

                return data;
        }

        private List<MarketTrendResponse.CategoryTrendData> generateCategoryTrendsData() {
                List<MarketTrendResponse.CategoryTrendData> data = new ArrayList<>();

                // Tạo dữ liệu mẫu
                data.add(MarketTrendResponse.CategoryTrendData.builder()
                                .category("Rau củ")
                                .quantitySold(1500L)
                                .revenue(BigDecimal.valueOf(3000000))
                                .growthRate(15.0)
                                .build());

                data.add(MarketTrendResponse.CategoryTrendData.builder()
                                .category("Trái cây")
                                .quantitySold(1200L)
                                .revenue(BigDecimal.valueOf(2400000))
                                .growthRate(10.0)
                                .build());

                data.add(MarketTrendResponse.CategoryTrendData.builder()
                                .category("Ngũ cốc")
                                .quantitySold(800L)
                                .revenue(BigDecimal.valueOf(1600000))
                                .growthRate(5.0)
                                .build());

                return data;
        }

        private List<MarketTrendResponse.ForecastData> generateForecastData() {
                List<MarketTrendResponse.ForecastData> data = new ArrayList<>();

                // Tạo dữ liệu mẫu
                data.add(MarketTrendResponse.ForecastData.builder()
                                .forecastPeriod("T7/2023")
                                .estimatedRevenue(BigDecimal.valueOf(3500000))
                                .popularCategory("Rau củ")
                                .confidence(85.0)
                                .build());

                data.add(MarketTrendResponse.ForecastData.builder()
                                .forecastPeriod("T8/2023")
                                .estimatedRevenue(BigDecimal.valueOf(3800000))
                                .popularCategory("Trái cây")
                                .confidence(80.0)
                                .build());

                data.add(MarketTrendResponse.ForecastData.builder()
                                .forecastPeriod("T9/2023")
                                .estimatedRevenue(BigDecimal.valueOf(4000000))
                                .popularCategory("Rau củ")
                                .confidence(75.0)
                                .build());

                return data;
        }

        private List<SystemPerformanceResponse.TimeSeriesData> generatePerformanceTimeSeriesData() {
                List<SystemPerformanceResponse.TimeSeriesData> data = new ArrayList<>();

                // Tạo dữ liệu mẫu cho 24 giờ
                Random random = new Random();
                LocalDateTime now = LocalDateTime.now();

                for (int i = 0; i < 24; i++) {
                        LocalDateTime timestamp = now.minusHours(i);

                        data.add(SystemPerformanceResponse.TimeSeriesData.builder()
                                        .timestamp(timestamp.format(DateTimeFormatter.ISO_LOCAL_TIME))
                                        .responseTime(100.0 + random.nextDouble() * 100)
                                        .errorRate(0.5 + random.nextDouble() * 2)
                                        .cpuUsage(30.0 + random.nextDouble() * 40)
                                        .memoryUsage(40.0 + random.nextDouble() * 30)
                                        .activeUsers((long) (50 + random.nextInt(100)))
                                        .build());
                }

                return data;
        }

        private List<SystemPerformanceResponse.ErrorData> generateErrorStatisticsData() {
                List<SystemPerformanceResponse.ErrorData> data = new ArrayList<>();

                // Tạo dữ liệu mẫu
                data.add(SystemPerformanceResponse.ErrorData.builder()
                                .errorType("Database connection")
                                .count(10L)
                                .percentage(50.0)
                                .severity("high")
                                .build());

                data.add(SystemPerformanceResponse.ErrorData.builder()
                                .errorType("Authentication")
                                .count(5L)
                                .percentage(25.0)
                                .severity("medium")
                                .build());

                data.add(SystemPerformanceResponse.ErrorData.builder()
                                .errorType("API timeout")
                                .count(3L)
                                .percentage(15.0)
                                .severity("medium")
                                .build());

                data.add(SystemPerformanceResponse.ErrorData.builder()
                                .errorType("Other")
                                .count(2L)
                                .percentage(10.0)
                                .severity("low")
                                .build());

                return data;
        }
}