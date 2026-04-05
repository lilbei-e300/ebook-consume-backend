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
public class OrderDeliveryStatusResponse {

    private Integer orderId;
    private String orderStatus;
    private LocalDateTime orderDate;
    private BigDecimal totalAmount;
    private String consumerName;
    private String consumerPhone;
    private String shippingAddress;
    private String transporterCompany;
    private Integer transporterId;
    private String transporterContact;
    private String estimatedDeliveryDate;
    private LocalDateTime actualDeliveryDate;
    private List<DeliveryUpdate> deliveryUpdates;
    private List<DeliveryIssue> deliveryIssues;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeliveryUpdate {
        private Integer updateId;
        private String status;
        private LocalDateTime updateTime;
        private String description;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeliveryIssue {
        private Integer issueId;
        private String issueDescription;
        private LocalDateTime reportedTime;
        private String status;
        private List<String> issueImages;
    }
}