package tch.com.identityservice.dto.payment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentStatusResponse {
    private String transactionId;
    private String orderId;
    private String amount;
    private String bankCode;
    private String orderInfo;
    private String responseCode;
    private String transactionStatus;
    private String bankTranNo;
    private String cardType;
    private LocalDateTime payDate;
    private String message;
}