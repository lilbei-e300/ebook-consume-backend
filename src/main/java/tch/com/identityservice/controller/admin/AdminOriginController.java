package tch.com.identityservice.controller.admin;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.response.ApiResponse;
import tch.com.identityservice.entity.ProductOrigin;
import tch.com.identityservice.entity.ProductOriginJourney;
import tch.com.identityservice.repository.ProductOriginJourneyRepository;
import tch.com.identityservice.repository.ProductOriginRepository;
import tch.com.identityservice.service.OriginTraceService;

import java.util.List;

/**
 * Controller xử lý các request liên quan đến quản lý thông tin truy xuất nguồn
 * gốc
 */
@RestController
@RequestMapping("/admin/origins")
@RequiredArgsConstructor
@Tag(name = "Admin - Quản lý nguồn gốc", description = "API quản lý thông tin truy xuất nguồn gốc sản phẩm")
public class AdminOriginController {

    private final OriginTraceService originTraceService;
    private final ProductOriginRepository productOriginRepository;
    private final ProductOriginJourneyRepository productOriginJourneyRepository;

    @GetMapping("/products/{productId}/qrcode")
    @Operation(summary = "Tạo mã QR cho sản phẩm", description = "Tạo và lưu trữ mã QR cho sản phẩm được chỉ định")
    public ResponseEntity<ApiResponse<String>> generateQrCode(@PathVariable Integer productId) {
        String qrCodeUrl = originTraceService.generateQrCode(productId);
        return ResponseEntity.ok(ApiResponse.success(qrCodeUrl, "Đã tạo mã QR cho sản phẩm"));
    }

    @GetMapping("/products/{productId}")
    @Operation(summary = "Lấy thông tin nguồn gốc của sản phẩm", description = "Lấy thông tin chi tiết về nguồn gốc của sản phẩm")
    public ResponseEntity<ApiResponse<ProductOrigin>> getProductOrigin(@PathVariable Integer productId) {
        ProductOrigin productOrigin = productOriginRepository.findByProductId(productId)
                .orElse(null);
        return ResponseEntity.ok(ApiResponse.success(productOrigin,
                productOrigin != null ? "Lấy thông tin nguồn gốc thành công" : "Không có thông tin nguồn gốc"));
    }

    @GetMapping("/products/{productId}/journey")
    @Operation(summary = "Lấy danh sách hành trình của sản phẩm", description = "Lấy thông tin chi tiết về hành trình của sản phẩm từ nông trại đến người tiêu dùng")
    public ResponseEntity<ApiResponse<List<ProductOriginJourney>>> getProductJourney(@PathVariable Integer productId) {
        List<ProductOriginJourney> journeys = productOriginJourneyRepository
                .findByProductIdOrderByTimestampAsc(productId);
        return ResponseEntity.ok(ApiResponse.success(journeys, "Lấy thông tin hành trình sản phẩm thành công"));
    }
}