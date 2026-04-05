package tch.com.identityservice.service.interfaces;

import tch.com.identityservice.dto.payment.VNPayPaymentRequest;
import tch.com.identityservice.dto.payment.VNPayPaymentResponse;
import tch.com.identityservice.dto.payment.PaymentStatusResponse;
import tch.com.identityservice.entity.User;

public interface PaymentService {
    /**
     * Tạo URL thanh toán VNPay
     * 
     * @param user    Người dùng thực hiện thanh toán
     * @param request Thông tin thanh toán
     * @return URL thanh toán VNPay
     */
    VNPayPaymentResponse createPaymentUrl(User user, VNPayPaymentRequest request);

    /**
     * Xử lý kết quả thanh toán từ VNPay
     * 
     * @param vnp_TxnRef       Mã giao dịch
     * @param vnp_Amount       Số tiền
     * @param vnp_BankCode     Mã ngân hàng
     * @param vnp_ResponseCode Mã phản hồi
     * @return Kết quả xử lý
     */
    boolean processPaymentResult(String vnp_TxnRef, String vnp_Amount, String vnp_BankCode, String vnp_ResponseCode);

    /**
     * Kiểm tra trạng thái thanh toán
     * 
     * @param transactionId Mã giao dịch
     * @return Thông tin chi tiết về trạng thái thanh toán
     */
    PaymentStatusResponse checkPaymentStatus(String transactionId);
}