package tch.com.identityservice.controller.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.request.ApiResponse;
import tch.com.identityservice.dto.request.admin.UserSearchRequest;
import tch.com.identityservice.dto.request.admin.UserStatusUpdateRequest;
import tch.com.identityservice.dto.request.admin.UserUpdateRequest;
import tch.com.identityservice.dto.response.admin.UserDetailResponse;
import tch.com.identityservice.dto.response.admin.UserListResponse;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.AppException;
import tch.com.identityservice.exception.ErrorCode;
import tch.com.identityservice.service.interfaces.AdminUserService;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
public class AdminUserController {

    AdminUserService adminUserService;

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<UserListResponse>> searchUsers(
            @RequestBody UserSearchRequest request,
            @AuthenticationPrincipal User admin) {

        try {
            // Kiểm tra quyền admin
            validateAdmin(admin);

            UserListResponse response = adminUserService.getUsers(request);

            ApiResponse<UserListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Lấy danh sách người dùng thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (Exception e) {
            ApiResponse<UserListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(400);
            apiResponse.setMessage("Lỗi: " + e.getMessage());
            return ResponseEntity.badRequest().body(apiResponse);
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserDetailResponse>> getUserDetail(
            @PathVariable Integer userId,
            @AuthenticationPrincipal User admin) {

        // Kiểm tra quyền admin
        validateAdmin(admin);

        UserDetailResponse response = adminUserService.getUserDetail(userId);

        ApiResponse<UserDetailResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Lấy thông tin chi tiết người dùng thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/{userId}/status")
    public ResponseEntity<ApiResponse<Void>> updateUserStatus(
            @PathVariable Integer userId,
            @RequestParam User.AccountStatus status,
            @AuthenticationPrincipal User admin) {
        try {
            adminUserService.updateUserStatus(userId, status, admin);

            ApiResponse<Void> response = new ApiResponse<>();
            response.setCode(200);
            response.setMessage("Cập nhật trạng thái người dùng thành công");
            return ResponseEntity.ok(response);
        } catch (AppException e) {
            ApiResponse<Void> response = new ApiResponse<>();
            response.setCode(e.getErrorCode().getStatus().value());
            response.setMessage(e.getMessage());
            return ResponseEntity.status(e.getErrorCode().getStatus()).body(response);
        }
    }

    @PutMapping("/info")
    public ResponseEntity<ApiResponse<Void>> updateUserInfo(
            @Valid @RequestBody UserUpdateRequest request,
            @AuthenticationPrincipal User admin) {

        // Kiểm tra quyền admin
        validateAdmin(admin);

        adminUserService.updateUserInfo(request);

        ApiResponse<Void> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Cập nhật thông tin người dùng thành công");

        return ResponseEntity.ok(apiResponse);
    }

    // Helper method để xác thực admin
    private void validateAdmin(User admin) {
        if (admin == null || admin.getRole() != User.UserRole.admin) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
    }
}