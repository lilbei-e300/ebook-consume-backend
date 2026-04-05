package tch.com.identityservice.controller.farmer;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.ApiResponse;
import tch.com.identityservice.dto.payment.VNPayPaymentRequest;
import tch.com.identityservice.dto.payment.VNPayPaymentResponse;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.service.interfaces.PaymentService;

@RestController
@RequestMapping("/farmer/payments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Farmer Payment API", description = "API để quản lý thanh toán cho nông dân")
public class FarmerPaymentController {

    private final PaymentService paymentService;

    @PostMapping("/vnpay/create")
    @Operation(summary = "Tạo URL thanh toán VNPay", description = "Tạo URL thanh toán VNPay cho nông dân")
    public ResponseEntity<ApiResponse<VNPayPaymentResponse>> createVNPayPayment(
            @AuthenticationPrincipal User farmer,
            @Valid @RequestBody VNPayPaymentRequest request) {

        log.info("Tạo URL thanh toán VNPay cho nông dân: {}", farmer.getUsername());
        VNPayPaymentResponse response = paymentService.createPaymentUrl(farmer, request);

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
}