package tch.com.identityservice.dto.response.farmer;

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
    private Integer id;
    private String orderCode;
    private String consumerName;
    private String consumerEmail;
    private String consumerPhone;
    private BigDecimal totalAmount;
    private String status;
    private String shippingAddress;
    private String phone;
    private List<OrderItemResponse> items;
    private List<TransportUpdateResponse> transportUpdates;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean canConfirmDelivery;
}