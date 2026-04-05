package tch.com.identityservice.controller.admin;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.request.ApiResponse;
import tch.com.identityservice.dto.request.admin.ProductActionRequest;
import tch.com.identityservice.dto.request.admin.ProductEditRequest;
import tch.com.identityservice.dto.request.admin.ProductSearchRequest;
import tch.com.identityservice.dto.request.admin.ProductSellApprovalRequest;
import tch.com.identityservice.dto.response.admin.AdminProductListResponse;
import tch.com.identityservice.dto.response.admin.AdminProductResponse;
import tch.com.identityservice.dto.response.admin.PendingSellProductListResponse;
import tch.com.identityservice.dto.response.admin.PendingSellProductResponse;
import tch.com.identityservice.entity.Product.SellStatus;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.AppException;
import tch.com.identityservice.exception.ErrorCode;
import tch.com.identityservice.service.interfaces.AdminProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/admin/products")
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
public class AdminProductController {

    AdminProductService adminProductService;

    /**
     * Lấy danh sách sản phẩm với filter và phân trang
     */
    @PostMapping("/search")
    public ResponseEntity<ApiResponse<AdminProductListResponse>> searchProducts(
            @RequestBody ProductSearchRequest request,
            @AuthenticationPrincipal User admin) {

        validateAdmin(admin);

        try {
            AdminProductListResponse response = adminProductService.getProducts(request);

            ApiResponse<AdminProductListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Lấy danh sách sản phẩm thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<AdminProductListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<AdminProductListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    /**
     * Lấy chi tiết sản phẩm
     */
    @GetMapping("/{productId}")
    public ResponseEntity<ApiResponse<AdminProductResponse>> getProductDetail(
            @PathVariable Integer productId,
            @AuthenticationPrincipal User admin) {

        validateAdmin(admin);

        try {
            AdminProductResponse response = adminProductService.getProductDetail(productId);

            ApiResponse<AdminProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Lấy thông tin sản phẩm thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<AdminProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<AdminProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    /**
     * Duyệt hoặc từ chối sản phẩm
     */
    @PostMapping("/review")
    public ResponseEntity<ApiResponse<AdminProductResponse>> reviewProduct(
            @Valid @RequestBody ProductActionRequest request,
            @AuthenticationPrincipal User admin) {

        validateAdmin(admin);

        try {
            AdminProductResponse response = adminProductService.reviewProduct(admin, request);

            ApiResponse<AdminProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage(
                    "Đã " + ("approved".equals(request.getStatus()) ? "duyệt" : "từ chối") + " sản phẩm thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<AdminProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<AdminProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    /**
     * Chỉnh sửa thông tin sản phẩm
     */
    @PutMapping("/{productId}")
    public ResponseEntity<ApiResponse<AdminProductResponse>> editProduct(
            @PathVariable Integer productId,
            @Valid @RequestBody ProductEditRequest request,
            @AuthenticationPrincipal User admin) {

        validateAdmin(admin);

        try {
            AdminProductResponse response = adminProductService.editProduct(admin, productId, request);

            ApiResponse<AdminProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Cập nhật sản phẩm thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<AdminProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<AdminProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    /**
     * Xóa sản phẩm
     */
    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
            @Valid @RequestBody ProductActionRequest request,
            @AuthenticationPrincipal User admin) {

        validateAdmin(admin);

        try {
            adminProductService.deleteProduct(admin, request);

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

    /**
     * Kiểm tra nguồn gốc sản phẩm
     */
    @PostMapping("/{productId}/verify-origin")
    public ResponseEntity<ApiResponse<AdminProductResponse>> verifyProductOrigin(
            @PathVariable Integer productId,
            @RequestParam boolean isVerified,
            @RequestParam String notes,
            @AuthenticationPrincipal User admin) {

        validateAdmin(admin);

        try {
            AdminProductResponse response = adminProductService.verifyProductOrigin(admin, productId, isVerified,
                    notes);

            ApiResponse<AdminProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Đã xác minh thông tin nguồn gốc sản phẩm");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<AdminProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<AdminProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    // Phương thức kiểm tra quyền admin
    private void validateAdmin(User user) {
        if (user == null || user.getRole() != User.UserRole.admin) {
            throw new AppException(ErrorCode.UNAUTHORIZED, "Chỉ admin mới có quyền thực hiện hành động này");
        }
    }

    /**
     * API endpoints xử lý đăng bán sản phẩm
     */

    /**
     * Lấy danh sách sản phẩm chờ duyệt đăng bán
     */
    @GetMapping("/sell-pending")
    public ResponseEntity<ApiResponse<PendingSellProductListResponse>> getPendingSellProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User admin) {

        validateAdmin(admin);

        try {
            PendingSellProductListResponse response = adminProductService.getPendingSellProducts(
                    keyword, category, page, size);

            ApiResponse<PendingSellProductListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Lấy danh sách sản phẩm chờ duyệt đăng bán thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<PendingSellProductListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<PendingSellProductListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    /**
     * Lấy thông tin chi tiết sản phẩm chờ duyệt đăng bán
     */
    @GetMapping("/sell-pending/{productId}")
    public ResponseEntity<ApiResponse<PendingSellProductResponse>> getPendingSellProductDetail(
            @PathVariable Integer productId,
            @AuthenticationPrincipal User admin) {

        validateAdmin(admin);

        try {
            PendingSellProductResponse response = adminProductService.getPendingSellProductDetail(productId);

            ApiResponse<PendingSellProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Lấy thông tin chi tiết sản phẩm chờ duyệt đăng bán thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<PendingSellProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<PendingSellProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }

    /**
     * Duyệt hoặc từ chối yêu cầu đăng bán sản phẩm
     */
    @PostMapping("/sell-review")
    public ResponseEntity<ApiResponse<PendingSellProductResponse>> reviewSellRequest(
            @Valid @RequestBody ProductSellApprovalRequest request,
            @AuthenticationPrincipal User admin) {

        validateAdmin(admin);

        try {
            PendingSellProductResponse response = adminProductService.reviewSellRequest(admin, request);

            ApiResponse<PendingSellProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            String action = request.getSellStatus() == SellStatus.approved ? "duyệt" : "từ chối";
            apiResponse.setMessage("Đã " + action + " yêu cầu đăng bán sản phẩm thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (AppException e) {
            ApiResponse<PendingSellProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(e.getErrorCode().getStatus().value());
            apiResponse.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(apiResponse);
        } catch (Exception e) {
            ApiResponse<PendingSellProductResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(500);
            apiResponse.setMessage("Lỗi hệ thống: " + e.getMessage());
            return ResponseEntity.internalServerError().body(apiResponse);
        }
    }
}