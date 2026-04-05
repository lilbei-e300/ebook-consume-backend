package tch.com.identityservice.dto.request.admin;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.Product.SellStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSellApprovalRequest {

    @NotNull(message = "ID sản phẩm không được để trống")
    private Integer productId;

    @NotNull(message = "Trạng thái phê duyệt không được để trống")
    private SellStatus sellStatus; // approved hoặc rejected

    private String rejectionReason; // Lý do từ chối nếu sellStatus = rejected
}