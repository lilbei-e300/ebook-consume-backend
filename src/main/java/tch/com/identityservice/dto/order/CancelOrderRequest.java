package tch.com.identityservice.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO cho yêu cầu hủy đơn hàng từ người tiêu dùng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancelOrderRequest {

    @NotNull(message = "Lý do hủy đơn hàng không được để trống")
    @NotBlank(message = "Lý do hủy đơn hàng không được để trống")
    @Size(min = 10, max = 500, message = "Lý do hủy đơn hàng phải từ 10 đến 500 ký tự")
    private String cancelReason;
}