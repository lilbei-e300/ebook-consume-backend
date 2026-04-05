package tch.com.identityservice.dto.request.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductActionRequest {

    @NotNull(message = "ID sản phẩm không được để trống")
    private Integer productId;

    @NotBlank(message = "Lý do không được để trống")
    private String reason;

    // Trạng thái mới để cập nhật (approved/rejected)
    private String status;
}