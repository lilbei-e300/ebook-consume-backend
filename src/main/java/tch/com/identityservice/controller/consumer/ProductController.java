package tch.com.identityservice.controller.consumer;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.ApiResponse;
import tch.com.identityservice.dto.response.ProductDetailResponse;
import tch.com.identityservice.service.interfaces.ProductService;
import tch.com.identityservice.service.interfaces.QRCodeService;

@RestController
@RequestMapping("/consumer/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Consumer Product API", description = "API để quản lý sản phẩm cho khách hàng")
public class ProductController {

    private final ProductService productService;
    private final QRCodeService qrCodeService;

    @GetMapping("/track/{productId}")
    @Operation(summary = "Truy xuất thông tin sản phẩm", description = "Truy xuất thông tin chi tiết về nguồn gốc và quy trình sản xuất của sản phẩm")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> trackProduct(
            @PathVariable Integer productId) {

        log.info("Truy xuất thông tin sản phẩm: {}", productId);

        ProductDetailResponse product = productService.getProductDetail(productId);

        ApiResponse<ProductDetailResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Truy xuất thông tin sản phẩm thành công");
        apiResponse.setData(product);

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/{productId}/qr-code")
    @Operation(summary = "Lấy mã QR của sản phẩm", description = "Lấy mã QR chứa thông tin chi tiết về sản phẩm")
    public ResponseEntity<ApiResponse<String>> getProductQRCode(
            @PathVariable Integer productId) {

        log.info("Lấy mã QR cho sản phẩm: {}", productId);

        String qrCode = productService.generateProductQRCode(productId);

        ApiResponse<String> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Lấy mã QR thành công");
        apiResponse.setData(qrCode);

        return ResponseEntity.ok(apiResponse);
    }
}