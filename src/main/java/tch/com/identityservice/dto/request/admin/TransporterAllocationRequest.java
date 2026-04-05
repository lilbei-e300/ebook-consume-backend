package tch.com.identityservice.dto.request.admin;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransporterAllocationRequest {

    @NotNull(message = "Mã đơn hàng không được để trống")
    private Integer orderId;

    @NotNull(message = "Mã đơn vị vận chuyển không được để trống")
    private Integer transporterId;

    private String allocationNote;

    private String estimatedDeliveryDate;
}