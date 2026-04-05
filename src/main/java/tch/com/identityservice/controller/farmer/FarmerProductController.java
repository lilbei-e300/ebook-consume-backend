package tch.com.identityservice.controller.farmer;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tch.com.identityservice.dto.request.ApiResponse;
import tch.com.identityservice.dto.request.farmer.ProductRequest;
import tch.com.identityservice.dto.request.farmer.ProductSellStatusUpdateRequest;
import tch.com.identityservice.dto.request.farmer.SellProductRequest;
import tch.com.identityservice.dto.response.farmer.ProductListResponse;
import tch.com.identityservice.dto.response.farmer.ProductResponse;
import tch.com.identityservice.dto.response.farmer.ProductStatusResponse;
import tch.com.identityservice.dto.response.farmer.SellableProductListResponse;
import tch.com.identityservice.entity.Product.SellStatus;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.AppException;
import tch.com.identityservice.exception.ErrorCode;
import tch.com.identityservice.service.interfaces.FarmerProductService;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/farmer/products")
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
public class FarmerProductController {

    FarmerProductService farmerProductService;

    @GetMapping
    public ResponseEntity<ApiResponse<ProductListResponse>> getProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User farmer) {

        try {
            // Kiểm tra quyền nông dân
            validateFarmer(farmer);

            ProductListResponse response = farmerProductService.getProducts(
                    farmer, keyword, category, status, page, size);

            ApiResponse<ProductListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Lấy danh sách sản phẩm thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<ProductListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<ProductListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductDetail(
            @PathVariable Integer productId,
            @AuthenticationPrincipal User farmer) {

        try {
            // Kiểm tra quyền nông dân
            validateFarmer(farmer);

            ProductResponse response = farmerProductService.getProductDetail(farmer, productId);

            ApiResponse<ProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Lấy thông tin chi tiết sản phẩm thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<ProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<ProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody ProductRequest request,
            @AuthenticationPrincipal User farmer) {

        try {
            // Kiểm tra quyền nông dân
            validateFarmer(farmer);

            ProductResponse response = farmerProductService.createProduct(farmer, request);

            ApiResponse<ProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Tạo sản phẩm mới thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<ProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<ProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Integer productId,
            @Valid @RequestBody ProductRequest request,
            @AuthenticationPrincipal User farmer) {

        try {
            // Kiểm tra quyền nông dân
            validateFarmer(farmer);

            ProductResponse response = farmerProductService.updateProduct(farmer, productId, request);

            ApiResponse<ProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Cập nhật sản phẩm thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<ProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<ProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @PathVariable Integer productId,
            @AuthenticationPrincipal User farmer) {

        try {
            // Kiểm tra quyền nông dân
            validateFarmer(farmer);

            farmerProductService.deleteProduct(farmer, productId);

            ApiResponse<Void> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Xóa sản phẩm thành công");

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<Void> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<Void> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    @PostMapping(value = "/{productId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<List<String>>> uploadProductImages(
            @PathVariable Integer productId,
            @RequestParam("images") List<MultipartFile> images,
            @AuthenticationPrincipal User farmer) {

        try {
            // Kiểm tra quyền nông dân
            validateFarmer(farmer);

            // Kiểm tra danh sách hình ảnh
            if (images == null || images.isEmpty()) {
                ApiResponse<List<String>> apiResponse = new ApiResponse<>();
                apiResponse.setCode(400);
                apiResponse.setMessage("Danh sách hình ảnh không được để trống");
                return ResponseEntity.badRequest().body(apiResponse);
            }

            List<String> imageUrls = farmerProductService.uploadProductImages(farmer, productId, images);

            ApiResponse<List<String>> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Upload hình ảnh sản phẩm thành công");
            apiResponse.setData(imageUrls);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<List<String>> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<List<String>> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Đã xảy ra lỗi: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    // Helper method
    private void validateFarmer(User user) {
        if (user == null || user.getRole() != User.UserRole.farmer) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Chỉ nông dân mới có quyền thực hiện hành động này");
        }
    }

    /* API endpoints cho usecase đăng bán sản phẩm */

    @GetMapping("/sellable")
    public ResponseEntity<ApiResponse<SellableProductListResponse>> getSellableProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User farmer) {

        try {
            // Kiểm tra quyền nông dân
            validateFarmer(farmer);

            SellableProductListResponse response = farmerProductService.getSellableProducts(
                    farmer, keyword, category, page, size);

            ApiResponse<SellableProductListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Lấy danh sách sản phẩm có thể đăng bán thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<SellableProductListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<SellableProductListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    @PostMapping("/sell")
    public ResponseEntity<ApiResponse<ProductStatusResponse>> sellProduct(
            @Valid @RequestBody SellProductRequest request,
            @AuthenticationPrincipal User farmer) {

        try {
            // Kiểm tra quyền nông dân
            validateFarmer(farmer);

            ProductStatusResponse response = farmerProductService.sellProduct(farmer, request);

            ApiResponse<ProductStatusResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Đăng bán sản phẩm thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<ProductStatusResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<ProductStatusResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    @PutMapping("/sell/status")
    public ResponseEntity<ApiResponse<ProductStatusResponse>> updateSellStatus(
            @Valid @RequestBody ProductSellStatusUpdateRequest request,
            @AuthenticationPrincipal User farmer) {

        try {
            // Kiểm tra quyền nông dân
            validateFarmer(farmer);

            ProductStatusResponse response = farmerProductService.updateSellStatus(farmer, request);

            ApiResponse<ProductStatusResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Cập nhật trạng thái đăng bán thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<ProductStatusResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<ProductStatusResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    @GetMapping("/{productId}/sell-status")
    public ResponseEntity<ApiResponse<ProductStatusResponse>> getProductSellStatus(
            @PathVariable Integer productId,
            @AuthenticationPrincipal User farmer) {

        try {
            // Kiểm tra quyền nông dân
            validateFarmer(farmer);

            ProductStatusResponse response = farmerProductService.getProductSellStatus(farmer, productId);

            ApiResponse<ProductStatusResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Lấy trạng thái đăng bán sản phẩm thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<ProductStatusResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<ProductStatusResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    @GetMapping("/selling")
    public ResponseEntity<ApiResponse<ProductListResponse>> getSellingProducts(
            @RequestParam(required = false) SellStatus sellStatus,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User farmer) {

        try {
            // Kiểm tra quyền nông dân
            validateFarmer(farmer);

            ProductListResponse response = farmerProductService.getSellingProducts(
                    farmer, sellStatus, keyword, page, size);

            ApiResponse<ProductListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Lấy danh sách sản phẩm đang bán thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<ProductListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<ProductListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }
}