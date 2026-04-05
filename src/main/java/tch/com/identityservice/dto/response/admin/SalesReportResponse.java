package tch.com.identityservice.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesReportResponse {
    // Tổng quan
    private BigDecimal totalRevenue;
    private Long totalOrders;
    private Long totalProductsSold;
    private BigDecimal averageOrderValue;

    // Dữ liệu theo thời gian
    private List<TimeSeriesData> timeSeriesData;

    // Dữ liệu theo vùng
    private List<RegionData> regionData;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeSeriesData {
        private String label; // Nhãn thời gian (ngày, tháng, quý)
        private BigDecimal revenue;
        private Long orderCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegionData {
        private String region;
        private BigDecimal revenue;
        private Long orderCount;
    }
}