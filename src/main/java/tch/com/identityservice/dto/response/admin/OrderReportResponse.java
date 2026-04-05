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
public class OrderReportResponse {
    // Tổng quan
    private Long totalOrders;
    private Long completedOrders;
    private Long processingOrders;
    private Long cancelledOrders;
    private Double completionRate;
    private Double cancellationRate;

    // Dữ liệu theo thời gian
    private List<TimeSeriesData> timeSeriesData;

    // Dữ liệu theo trạng thái
    private List<StatusData> statusData;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeSeriesData {
        private String label; // Nhãn thời gian (ngày, tháng, quý)
        private Long orderCount;
        private Long completedCount;
        private Long cancelledCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusData {
        private String status;
        private Long count;
        private Double percentage;
    }
}