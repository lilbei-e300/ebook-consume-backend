package tch.com.identityservice.controller.consumer;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.request.ApiResponse;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.service.interfaces.OrderService;
import tch.com.identityservice.service.interfaces.QRCodeService;

@RestController
@RequestMapping("/consumer/orders")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Consumer Order API", description = "API để quản lý đơn hàng cho khách hàng")
public class ConsumerOrderController {

    private final OrderService orderService;
    private final QRCodeService qrCodeService;

    @GetMapping("/{orderId}/qr-code")
    @Operation(summary = "Lấy mã QR của đơn hàng", description = "Lấy mã QR chứa thông tin đơn hàng và nguồn gốc sản phẩm")
    public ResponseEntity<ApiResponse<String>> getOrderQRCode(
            @AuthenticationPrincipal User consumer,
            @PathVariable Integer orderId) {

        log.info("Lấy mã QR cho đơn hàng: {} của khách hàng: {}", orderId, consumer.getUsername());

        // Lấy thông tin đơn hàng
        Order order = orderService.getOrderByIdAndConsumer(orderId, consumer);

        // Tạo mã QR
        String qrCode = qrCodeService.generateOrderQRCode(order);

        ApiResponse<String> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Lấy mã QR thành công");
        apiResponse.setData(qrCode);

        return ResponseEntity.ok(apiResponse);
    }
}