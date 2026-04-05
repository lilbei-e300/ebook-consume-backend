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
public class SellProductRequest {

    @NotNull(message = "ID sản phẩm không được để trống")
    private Integer productId;

    private String note; // Ghi chú khi đăng bán (nếu có)
}