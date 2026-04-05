package tch.com.identityservice.dto.request.farmer;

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
public class ProductSellStatusUpdateRequest {

    @NotNull(message = "ID sản phẩm không được để trống")
    private Integer productId;

    @NotNull(message = "Trạng thái mới không được để trống")
    private SellStatus newStatus;

    private String note; // Ghi chú khi cập nhật trạng thái (nếu có)
}