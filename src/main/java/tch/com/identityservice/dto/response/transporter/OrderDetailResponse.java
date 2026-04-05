package tch.com.identityservice.dto.response.transporter;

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
public class OrderDetailResponse {
    private Integer orderId;
    private String orderStatus;
    private LocalDateTime orderDate;
    private LocalDateTime estimatedDeliveryDate;
    private String consumerName;
    private String consumerPhone;
    private String shippingAddress;
    private BigDecimal orderAmount;
    private List<OrderItemDetail> items;
    private List<TransportUpdateDetail> transportUpdates;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemDetail {
        private Integer itemId;
        private String productName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransportUpdateDetail {
        private Integer updateId;
        private String status;
        private LocalDateTime updateTime;
        private String issueDescription;
        private String issueImages;
    }
}