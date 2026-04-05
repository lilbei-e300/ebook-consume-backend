package tch.com.identityservice.dto.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VNPayPaymentResponse {
    private String paymentUrl;
    private String transactionId;
    private String orderId;
    private String amount;
    private String bankCode;
    private String orderInfo;
    private String responseCode;
    private String message;
}