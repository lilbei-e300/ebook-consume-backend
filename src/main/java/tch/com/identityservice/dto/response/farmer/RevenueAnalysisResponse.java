package tch.com.identityservice.dto.response.farmer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RevenueAnalysisResponse {
    // Thông tin giai đoạn phân tích
    private LocalDate startDate;
    private LocalDate endDate;
    private String period; // day, week, month, year

    // Tổng quan doanh thu
    private BigDecimal totalRevenue;
    private BigDecimal revenueGrowth; // % tăng trưởng so với kỳ trước
    private BigDecimal averageOrderValue;
    private Integer totalOrders;

    // Doanh thu theo sản phẩm
    private List<ProductRevenue> productRevenues;

    // Doanh thu theo thời gian
    private Map<String, BigDecimal> revenueByTime; // key: thời gian (ngày/tuần/tháng), value: doanh thu
    private Map<String, Integer> ordersByTime; // key: thời gian (ngày/tuần/tháng), value: số đơn hàng

    // Phân tích lợi nhuận (nếu có thông tin chi phí)
    private BigDecimal estimatedProfit; // Lợi nhuận ước tính
    private BigDecimal profitMargin; // Tỷ suất lợi nhuận (%)

    // Doanh thu theo khu vực (nếu có thông tin)
    private Map<String, BigDecimal> revenueByRegion; // key: khu vực, value: doanh thu

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductRevenue {
        private Integer productId;
        private String productName;
        private String imageUrl;
        private Integer soldQuantity;
        private BigDecimal revenue;
        private BigDecimal revenuePercentage; // % trong tổng doanh thu
        private BigDecimal growthRate; // % tăng trưởng so với kỳ trước
        private List<TimePoint> revenueTimeline; // doanh thu theo thời gian
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimePoint {
        private String date;
        private BigDecimal revenue;
        private Integer quantitySold;
    }
}