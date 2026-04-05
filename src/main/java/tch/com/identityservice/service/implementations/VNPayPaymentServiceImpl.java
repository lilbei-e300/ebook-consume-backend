package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.annotation.Primary;
import tch.com.identityservice.dto.payment.VNPayPaymentRequest;
import tch.com.identityservice.dto.payment.VNPayPaymentResponse;
import tch.com.identityservice.dto.payment.PaymentStatusResponse;
import tch.com.identityservice.dto.response.OrderResponse;
import tch.com.identityservice.entity.*;
import tch.com.identityservice.repository.CartRepository;
import tch.com.identityservice.repository.PaymentTransactionRepository;
import tch.com.identityservice.service.interfaces.OrderService;
import tch.com.identityservice.service.interfaces.PaymentService;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@Primary
@RequiredArgsConstructor
public class VNPayPaymentServiceImpl implements PaymentService {

    @Value("${vnpay.tmnCode}")
    private String vnp_TmnCode;

    @Value("${vnpay.secretKey}")
    private String vnp_HashSecret;

    @Value("${vnpay.url}")
    private String vnp_Url;

    @Value("${vnpay.returnUrl}")
    private String vnp_ReturnUrl;

    private final PaymentTransactionRepository paymentTransactionRepository;
    private final CartRepository cartRepository;
    private final OrderService orderService;

    @Override
    public VNPayPaymentResponse createPaymentUrl(User user, VNPayPaymentRequest request) {
        try {
            String vnp_TxnRef = "VNPAY" + System.currentTimeMillis();
            String vnp_OrderInfo = request.getOrderInfo();
            String vnp_OrderType = "other";
            String vnp_Locale = "vn";
            String vnp_IpAddr = "127.0.0.1";
            String vnp_CurrCode = "VND";
            String vnp_Command = "pay";
            String vnp_Version = "2.1.0";
            String vnp_BankCode = "NCB"; // Sử dụng NCB cho môi trường test

            // Convert amount to VNPay format (multiply by 100)
            long vnp_Amount = request.getAmount().multiply(new BigDecimal("100")).longValue();

            // Create date
            Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
            SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
            String vnp_CreateDate = formatter.format(cld.getTime());

            // Build data for hash
            Map<String, String> vnp_Params = new HashMap<>();
            vnp_Params.put("vnp_Version", vnp_Version);
            vnp_Params.put("vnp_Command", vnp_Command);
            vnp_Params.put("vnp_TmnCode", vnp_TmnCode);
            vnp_Params.put("vnp_Amount", String.valueOf(vnp_Amount));
            vnp_Params.put("vnp_CreateDate", vnp_CreateDate);
            vnp_Params.put("vnp_CurrCode", vnp_CurrCode);
            vnp_Params.put("vnp_IpAddr", vnp_IpAddr);
            vnp_Params.put("vnp_Locale", vnp_Locale);
            vnp_Params.put("vnp_OrderInfo", vnp_OrderInfo);
            vnp_Params.put("vnp_OrderType", vnp_OrderType);
            vnp_Params.put("vnp_ReturnUrl", vnp_ReturnUrl);
            vnp_Params.put("vnp_TxnRef", vnp_TxnRef);
            vnp_Params.put("vnp_BankCode", vnp_BankCode);
            vnp_Params.put("vnp_ExpireDate", formatter.format(new Date(cld.getTimeInMillis() + 15 * 60 * 1000))); // 15
                                                                                                                  // phút

            // Sort params by key
            List<String> fieldNames = new ArrayList<>(vnp_Params.keySet());
            Collections.sort(fieldNames);

            // Build hash data
            StringBuilder hashData = new StringBuilder();
            StringBuilder query = new StringBuilder();
            Iterator<String> itr = fieldNames.iterator();
            while (itr.hasNext()) {
                String fieldName = itr.next();
                String fieldValue = vnp_Params.get(fieldName);
                if ((fieldValue != null) && (fieldValue.length() > 0)) {
                    // Build query
                    query.append(URLEncoder.encode(fieldName, StandardCharsets.US_ASCII.toString()));
                    query.append('=');
                    query.append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII.toString()));
                    // Build hash data
                    hashData.append(fieldName);
                    hashData.append('=');
                    hashData.append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII.toString()));
                    if (itr.hasNext()) {
                        query.append('&');
                        hashData.append('&');
                    }
                }
            }

            // Create secure hash
            String vnp_SecureHash = hmacSHA512(vnp_HashSecret, hashData.toString());
            query.append("&vnp_SecureHash=").append(vnp_SecureHash);

            String paymentUrl = vnp_Url + "?" + query.toString();

            log.info("VNPay Payment URL: {}", paymentUrl);
            log.info("Hash Data: {}", hashData.toString());
            log.info("Secure Hash: {}", vnp_SecureHash);

            // Lưu thông tin giao dịch
            PaymentTransaction transaction = PaymentTransaction.builder()
                    .transactionId(vnp_TxnRef)
                    .orderId(request.getOrderId())
                    .amount(request.getAmount())
                    .bankCode(vnp_BankCode)
                    .orderInfo(vnp_OrderInfo)
                    .responseCode("01") // 01: Chờ thanh toán
                    .transactionStatus("01") // 01: Chờ thanh toán
                    .user(user)
                    .build();
            paymentTransactionRepository.save(transaction);

            return VNPayPaymentResponse.builder()
                    .paymentUrl(paymentUrl)
                    .transactionId(vnp_TxnRef)
                    .orderId(request.getOrderId())
                    .amount(String.valueOf(request.getAmount()))
                    .bankCode(vnp_BankCode)
                    .orderInfo(vnp_OrderInfo)
                    .responseCode("01") // 01: Chờ thanh toán
                    .message("Tạo URL thanh toán thành công")
                    .build();

        } catch (Exception e) {
            log.error("Lỗi khi tạo URL thanh toán VNPay", e);
            throw new RuntimeException("Không thể tạo URL thanh toán VNPay", e);
        }
    }

    @Override
    @Transactional
    public boolean processPaymentResult(String vnp_TxnRef, String vnp_Amount, String vnp_BankCode,
            String vnp_ResponseCode) {
        try {
            // Tìm giao dịch theo mã
            Optional<PaymentTransaction> transactionOpt = paymentTransactionRepository.findByTransactionId(vnp_TxnRef);
            if (transactionOpt.isPresent()) {
                PaymentTransaction transaction = transactionOpt.get();

                // Cập nhật trạng thái giao dịch
                transaction.setResponseCode(vnp_ResponseCode);
                transaction.setTransactionStatus(vnp_ResponseCode);
                transaction.setPayDate(LocalDateTime.now());

                // Nếu thanh toán thành công
                if ("00".equals(vnp_ResponseCode)) {
                    // Tìm giỏ hàng của người dùng
                    Optional<Cart> cartOpt = cartRepository.findByUser(transaction.getUser());
                    if (cartOpt.isPresent()) {
                        Cart cart = cartOpt.get();

                        try {
                            // Tạo đơn hàng từ giỏ hàng
                            OrderResponse orderResponse = orderService.createOrderFromCart(transaction.getUser(), cart);

                            // Cập nhật orderId trong giao dịch
                            transaction.setOrderId(String.valueOf(orderResponse.getId()));

                            // Xóa giỏ hàng
                            cart.clearCart();
                            cartRepository.save(cart);

                            log.info("Đã tạo đơn hàng thành công từ giỏ hàng, OrderId: {}", orderResponse.getId());
                        } catch (Exception e) {
                            log.error("Lỗi khi tạo đơn hàng từ giỏ hàng", e);
                            throw e;
                        }
                    } else {
                        log.error("Không tìm thấy giỏ hàng của người dùng: {}", transaction.getUser().getUsername());
                        throw new RuntimeException("Không tìm thấy giỏ hàng");
                    }
                }

                paymentTransactionRepository.save(transaction);
                return "00".equals(vnp_ResponseCode);
            }
            return false;
        } catch (Exception e) {
            log.error("Lỗi khi xử lý kết quả thanh toán", e);
            throw new RuntimeException("Không thể xử lý kết quả thanh toán", e);
        }
    }

    @Override
    public PaymentStatusResponse checkPaymentStatus(String transactionId) {
        try {
            // Tìm giao dịch theo mã
            Optional<PaymentTransaction> transactionOpt = paymentTransactionRepository
                    .findByTransactionId(transactionId);
            if (transactionOpt.isPresent()) {
                PaymentTransaction transaction = transactionOpt.get();
                return PaymentStatusResponse.builder()
                        .transactionId(transaction.getTransactionId())
                        .orderId(transaction.getOrderId())
                        .amount(transaction.getAmount().toString())
                        .bankCode(transaction.getBankCode())
                        .orderInfo(transaction.getOrderInfo())
                        .responseCode(transaction.getResponseCode())
                        .transactionStatus(transaction.getTransactionStatus())
                        .bankTranNo(transaction.getBankTranNo())
                        .cardType(transaction.getCardType())
                        .payDate(transaction.getPayDate())
                        .message("00".equals(transaction.getResponseCode()) ? "Thanh toán thành công"
                                : "Đang chờ thanh toán")
                        .build();
            }
            throw new RuntimeException("Không tìm thấy giao dịch thanh toán");
        } catch (Exception e) {
            log.error("Lỗi khi kiểm tra trạng thái thanh toán", e);
            throw new RuntimeException("Không thể kiểm tra trạng thái thanh toán", e);
        }
    }

    private String hmacSHA512(String key, String data) {
        try {
            javax.crypto.Mac hmac = javax.crypto.Mac.getInstance("HmacSHA512");
            javax.crypto.spec.SecretKeySpec secretKey = new javax.crypto.spec.SecretKeySpec(
                    key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            hmac.init(secretKey);
            byte[] hash = hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1)
                    hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            log.error("Lỗi khi tạo secure hash", e);
            throw new RuntimeException("Không thể tạo secure hash", e);
        }
    }
}