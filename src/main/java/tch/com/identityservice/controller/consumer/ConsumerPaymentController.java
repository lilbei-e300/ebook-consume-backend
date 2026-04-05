package tch.com.identityservice.controller.consumer;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.ApiResponse;
import tch.com.identityservice.dto.payment.VNPayPaymentRequest;
import tch.com.identityservice.dto.payment.VNPayPaymentResponse;
import tch.com.identityservice.dto.payment.PaymentStatusResponse;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.service.interfaces.PaymentService;
import org.springframework.beans.factory.annotation.Qualifier;

@RestController
@RequestMapping("/consumer/payments")
@Slf4j
@Tag(name = "Consumer Payment API", description = "API để quản lý thanh toán cho khách hàng")
public class ConsumerPaymentController {

    private final PaymentService paymentService;

    public ConsumerPaymentController(@Qualifier("VNPayPaymentServiceImpl") PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/vnpay/create")
    @Operation(summary = "Tạo URL thanh toán VNPay", description = "Tạo URL thanh toán VNPay cho khách hàng")
    public ResponseEntity<ApiResponse<VNPayPaymentResponse>> createVNPayPayment(
            @AuthenticationPrincipal User consumer,
            @Valid @RequestBody VNPayPaymentRequest request) {

        log.info("Tạo URL thanh toán VNPay cho khách hàng: {}", consumer.getUsername());
        VNPayPaymentResponse response = paymentService.createPaymentUrl(consumer, request);

        ApiResponse<VNPayPaymentResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Tạo URL thanh toán thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/vnpay/return")
    @Operation(summary = "Xử lý kết quả thanh toán VNPay", description = "Xử lý kết quả thanh toán từ VNPay")
    public ResponseEntity<ApiResponse<String>> processVNPayReturn(
            @RequestParam("vnp_TxnRef") String vnp_TxnRef,
            @RequestParam("vnp_Amount") String vnp_Amount,
            @RequestParam("vnp_BankCode") String vnp_BankCode,
            @RequestParam("vnp_ResponseCode") String vnp_ResponseCode) {

        log.info("Xử lý kết quả thanh toán VNPay - Mã giao dịch: {}", vnp_TxnRef);
        boolean success = paymentService.processPaymentResult(vnp_TxnRef, vnp_Amount, vnp_BankCode, vnp_ResponseCode);

        ApiResponse<String> apiResponse = new ApiResponse<>();
        if (success) {
            apiResponse.setCode(200);
            apiResponse.setMessage("Thanh toán thành công");
            apiResponse.setData("Thanh toán đã được xử lý thành công");
        } else {
            apiResponse.setCode(400);
            apiResponse.setMessage("Thanh toán thất bại");
            apiResponse.setData("Có lỗi xảy ra trong quá trình thanh toán");
        }

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/vnpay/status/{transactionId}")
    @Operation(summary = "Kiểm tra trạng thái thanh toán", description = "Kiểm tra trạng thái thanh toán dựa trên mã giao dịch")
    public ResponseEntity<ApiResponse<PaymentStatusResponse>> checkPaymentStatus(
            @PathVariable String transactionId) {

        log.info("Kiểm tra trạng thái thanh toán - Mã giao dịch: {}", transactionId);
        PaymentStatusResponse response = paymentService.checkPaymentStatus(transactionId);

        ApiResponse<PaymentStatusResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Lấy trạng thái thanh toán thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }
}