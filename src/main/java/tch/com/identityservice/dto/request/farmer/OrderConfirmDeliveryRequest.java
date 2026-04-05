package tch.com.identityservice.dto.request.farmer;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderConfirmDeliveryRequest {

    @NotNull(message = "ID đơn hàng không được để trống")
    private Integer orderId;

    private String note; // Ghi chú khi xác nhận giao hàng (nếu có)
}