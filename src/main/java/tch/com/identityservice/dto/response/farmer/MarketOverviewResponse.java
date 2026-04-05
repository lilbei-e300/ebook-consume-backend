package tch.com.identityservice.dto.response.farmer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketOverviewResponse {
    // Tổng quan doanh thu
    private BigDecimal totalRevenue;
    private BigDecimal monthlyRevenue;
    private BigDecimal weeklyRevenue;
    private BigDecimal dailyRevenue;
    private BigDecimal revenueGrowth; // % tăng trưởng so với kỳ trước

    // Sản phẩm bán chạy
    private List<TopSellingProduct> topSellingProducts;

    // Xu hướng thị trường
    private Map<String, BigDecimal> monthlyRevenueChart; // key: tháng/năm, value: doanh thu
    private Map<String, Integer> monthlySalesChart; // key: tháng/năm, value: số lượng bán

    // Thông tin tổng quan
    private Integer totalCompletedOrders;
    private Integer totalProducts;
    private Integer totalActiveProducts;

    // Khách hàng top
    private List<TopCustomer> topCustomers;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopSellingProduct {
        private Integer productId;
        private String productName;
        private String imageUrl;
        private Integer soldQuantity;
        private BigDecimal revenue;
        private BigDecimal growthRate; // % tăng trưởng so với kỳ trước
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopCustomer {
        private Integer customerId;
        private String customerName;
        private Integer ordersCount;
        private BigDecimal totalSpent;
    }
}