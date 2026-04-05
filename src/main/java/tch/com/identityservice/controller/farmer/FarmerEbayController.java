package tch.com.identityservice.controller.farmer;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.ApiResponse;
import tch.com.identityservice.entity.Product;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.AppException;
import tch.com.identityservice.exception.ErrorCode;
import tch.com.identityservice.service.interfaces.FarmerProductService;
import tch.com.identityservice.service.interfaces.MarketplaceIntegrationService;

@RestController
@RequestMapping("/ebay")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Farmer eBay Integration API", description = "API để quản lý việc đăng sản phẩm lên eBay")
public class FarmerEbayController {

    private final FarmerProductService farmerProductService;
    private final MarketplaceIntegrationService marketplaceIntegrationService;

    @PostMapping("/products/{productId}/list")
    @Operation(summary = "Đăng sản phẩm lên eBay", description = "Đăng một sản phẩm lên eBay marketplace")
    public ResponseEntity<ApiResponse<String>> listProductOnEbay(
            @PathVariable Integer productId,
            @AuthenticationPrincipal User farmer) {
        try {
            // Kiểm tra quyền nông dân
            if (farmer == null || farmer.getRole() != User.UserRole.farmer) {
                throw new AppException(ErrorCode.UNAUTHORIZED, "Chỉ nông dân mới có quyền thực hiện hành động này");
            }

            // Lấy thông tin sản phẩm
            Product product = farmerProductService.getProductById(productId);

            // Kiểm tra sản phẩm đã được admin duyệt chưa
            if (product.getStatus() != Product.ProductStatus.approved) {
                throw new AppException(ErrorCode.INVALID_REQUEST, "Sản phẩm chưa được admin phê duyệt");
            }

            // Đăng sản phẩm lên eBay
            boolean success = marketplaceIntegrationService.postToEbaySandbox(product);

            if (success) {
                return ResponseEntity.ok(ApiResponse.success("Đăng sản phẩm lên eBay thành công"));
            } else {
                throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR, "Không thể đăng sản phẩm lên eBay");
            }

        } catch (AppException e) {
            return ResponseEntity.status(e.getErrorCode().getStatus())
                    .body(ApiResponse.error(e.getMessage(), e.getErrorCode().getStatus()));
        } catch (Exception e) {
            log.error("Lỗi khi đăng sản phẩm lên eBay: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Lỗi hệ thống: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    @PutMapping("/products/{productId}/update")
    @Operation(summary = "Cập nhật sản phẩm trên eBay", description = "Cập nhật thông tin sản phẩm đã đăng trên eBay")
    public ResponseEntity<ApiResponse<String>> updateProductOnEbay(
            @PathVariable Integer productId,
            @AuthenticationPrincipal User farmer) {
        try {
            // Kiểm tra quyền nông dân
            if (farmer == null || farmer.getRole() != User.UserRole.farmer) {
                throw new AppException(ErrorCode.UNAUTHORIZED, "Chỉ nông dân mới có quyền thực hiện hành động này");
            }

            // Lấy thông tin sản phẩm
            Product product = farmerProductService.getProductById(productId);

            // Kiểm tra sản phẩm đã được đăng lên eBay chưa
            if (product.getEbayItemId() == null || product.getEbayItemId().isEmpty()) {
                throw new AppException(ErrorCode.INVALID_REQUEST, "Sản phẩm chưa được đăng lên eBay");
            }

            // Cập nhật sản phẩm trên eBay
            boolean success = marketplaceIntegrationService.updateOnEbaySandbox(product);

            if (success) {
                return ResponseEntity.ok(ApiResponse.success("Cập nhật sản phẩm trên eBay thành công"));
            } else {
                throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR, "Không thể cập nhật sản phẩm trên eBay");
            }

        } catch (AppException e) {
            return ResponseEntity.status(e.getErrorCode().getStatus())
                    .body(ApiResponse.error(e.getMessage(), e.getErrorCode().getStatus()));
        } catch (Exception e) {
            log.error("Lỗi khi cập nhật sản phẩm trên eBay: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Lỗi hệ thống: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }

    @DeleteMapping("/products/{productId}/remove")
    @Operation(summary = "Xóa sản phẩm khỏi eBay", description = "Xóa một sản phẩm đã đăng trên eBay")
    public ResponseEntity<ApiResponse<String>> removeProductFromEbay(
            @PathVariable Integer productId,
            @AuthenticationPrincipal User farmer) {
        try {
            // Kiểm tra quyền nông dân
            if (farmer == null || farmer.getRole() != User.UserRole.farmer) {
                throw new AppException(ErrorCode.UNAUTHORIZED, "Chỉ nông dân mới có quyền thực hiện hành động này");
            }

            // Lấy thông tin sản phẩm
            Product product = farmerProductService.getProductById(productId);

            // Kiểm tra sản phẩm đã được đăng lên eBay chưa
            if (product.getEbayItemId() == null || product.getEbayItemId().isEmpty()) {
                throw new AppException(ErrorCode.INVALID_REQUEST, "Sản phẩm chưa được đăng lên eBay");
            }

            // Xóa sản phẩm khỏi eBay
            boolean success = marketplaceIntegrationService.deleteFromEbaySandbox(product);

            if (success) {
                return ResponseEntity.ok(ApiResponse.success("Xóa sản phẩm khỏi eBay thành công"));
            } else {
                throw new AppException(ErrorCode.INTERNAL_SERVER_ERROR, "Không thể xóa sản phẩm khỏi eBay");
            }

        } catch (AppException e) {
            return ResponseEntity.status(e.getErrorCode().getStatus())
                    .body(ApiResponse.error(e.getMessage(), e.getErrorCode().getStatus()));
        } catch (Exception e) {
            log.error("Lỗi khi xóa sản phẩm khỏi eBay: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Lỗi hệ thống: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR));
        }
    }
}