package tch.com.identityservice.controller.consumer;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.response.ApiResponse;
import tch.com.identityservice.dto.response.origin.ProductOriginDto;
import tch.com.identityservice.service.OriginTraceService;

/**
 * Controller xử lý các request liên quan đến truy xuất nguồn gốc sản phẩm
 */
@RestController
@RequestMapping("/trace")
@RequiredArgsConstructor
@Tag(name = "Truy xuất nguồn gốc", description = "API cho phép truy xuất nguồn gốc của sản phẩm")
public class ConsumerOriginTraceController {

    private final OriginTraceService originTraceService;

    @GetMapping("/qr/{qrCode}")
    @Operation(summary = "Truy xuất nguồn gốc sản phẩm bằng mã QR", description = "Trả về thông tin chi tiết về nguồn gốc của sản phẩm dựa vào mã QR")
    public ResponseEntity<ApiResponse<ProductOriginDto>> traceByQrCode(@PathVariable String qrCode) {
        ProductOriginDto productOrigin = originTraceService.traceByQrCode(qrCode);
        return ResponseEntity.ok(ApiResponse.success(productOrigin, "Truy xuất nguồn gốc thành công"));
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "Truy xuất nguồn gốc sản phẩm bằng ID sản phẩm", description = "Trả về thông tin chi tiết về nguồn gốc của sản phẩm dựa vào ID sản phẩm")
    public ResponseEntity<ApiResponse<ProductOriginDto>> traceByProductId(@PathVariable Integer productId) {
        ProductOriginDto productOrigin = originTraceService.traceByProductId(productId);
        return ResponseEntity.ok(ApiResponse.success(productOrigin, "Truy xuất nguồn gốc thành công"));
    }

    @GetMapping("/order/{orderId}/product/{productId}")
    @Operation(summary = "Truy xuất nguồn gốc sản phẩm trong đơn hàng", description = "Trả về thông tin chi tiết về nguồn gốc của sản phẩm trong một đơn hàng cụ thể")
    public ResponseEntity<ApiResponse<ProductOriginDto>> traceByOrderAndProduct(
            @PathVariable Integer orderId,
            @PathVariable Integer productId) {
        ProductOriginDto productOrigin = originTraceService.traceByOrderAndProduct(orderId, productId);
        return ResponseEntity.ok(ApiResponse.success(productOrigin, "Truy xuất nguồn gốc thành công"));
    }
}