package tch.com.identityservice.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransporterDetailResponse {

    private Integer id;
    private String companyName;
    private String contactInfo;
    private String serviceArea;
    private String vehicleType;
    private Integer vehicleCapacity;
    private BigDecimal rating;
    private Integer totalOrdersCompleted;
    private Integer totalOrdersAssigned;
    private Integer totalOrdersCancelled;
    private String status;
    private String email;
    private String phone;
    private LocalDateTime registeredAt;
    private List<TransporterOrderSummary> recentOrders;
    private List<TransporterReviewSummary> recentReviews;
    private PerformanceMetrics performanceMetrics;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransporterOrderSummary {
        private Integer orderId;
        private String orderStatus;
        private LocalDateTime orderDate;
        private LocalDateTime deliveryDate;
        private String consumerName;
        private String shippingAddress;
        private BigDecimal orderAmount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransporterReviewSummary {
        private Long reviewId;
        private BigDecimal rating;
        private String comment;
        private LocalDateTime reviewDate;
        private String adminName;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PerformanceMetrics {
        private BigDecimal onTimeDeliveryRate;
        private BigDecimal averageDeliveryTime;
        private BigDecimal cancellationRate;
        private BigDecimal customerSatisfactionScore;
        private BigDecimal problemResolutionScore;
        private Integer activeOrdersCount;
    }
}