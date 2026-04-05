package tch.com.identityservice.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemPerformanceResponse {
    // Tổng quan hiệu suất
    private Double averageResponseTime; // milliseconds
    private Double errorRate; // percentage
    private Double cpuUsage; // percentage
    private Double memoryUsage; // percentage
    private Long activeUsers;
    private Long activeSessions;

    // Dữ liệu hiệu suất theo thời gian
    private List<TimeSeriesData> timeSeriesData;

    // Thống kê lỗi
    private List<ErrorData> errorStatistics;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeSeriesData {
        private String timestamp;
        private Double responseTime; // milliseconds
        private Double errorRate; // percentage
        private Double cpuUsage; // percentage
        private Double memoryUsage; // percentage
        private Long activeUsers;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorData {
        private String errorType;
        private Long count;
        private Double percentage;
        private String severity;
    }
}