package tch.com.identityservice.dto.payment;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VNPayPaymentRequest {
    @NotNull(message = "Số tiền thanh toán không được để trống")
    @Min(value = 1000, message = "Số tiền thanh toán tối thiểu là 1,000 VNĐ")
    private BigDecimal amount;

    @NotBlank(message = "Mã đơn hàng không được để trống")
    private String orderId;

    @NotBlank(message = "Nội dung thanh toán không được để trống")
    private String orderInfo;

    private String bankCode; // Mã ngân hàng (nếu có)
}