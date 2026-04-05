package tch.com.identityservice.controller.farmer;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tch.com.identityservice.dto.request.farmer.ChangePasswordRequest;
import tch.com.identityservice.dto.request.farmer.UpdateFarmerProfileRequest;
import tch.com.identityservice.dto.response.ApiResponse;
import tch.com.identityservice.dto.response.farmer.FarmerProfileResponse;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.service.interfaces.FarmerProfileService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/farmer/profile")
public class FarmerProfileController {

    private final FarmerProfileService farmerProfileService;

    /**
     * Lấy thông tin profile của nông dân
     * 
     * @param user Thông tin người dùng hiện tại (được xác thực)
     * @return Thông tin profile của nông dân
     */
    @GetMapping
    public ResponseEntity<ApiResponse<FarmerProfileResponse>> getProfile(
            @AuthenticationPrincipal User user) {
        FarmerProfileResponse profile = farmerProfileService.getProfile(user);
        return ResponseEntity.ok(ApiResponse.success(profile, "Lấy thông tin profile thành công"));
    }

    /**
     * Cập nhật thông tin profile của nông dân
     * 
     * @param user    Thông tin người dùng hiện tại (được xác thực)
     * @param request Thông tin cần cập nhật
     * @return Thông tin profile sau khi cập nhật
     */
    @PutMapping
    public ResponseEntity<ApiResponse<FarmerProfileResponse>> updateProfile(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateFarmerProfileRequest request) {
        FarmerProfileResponse updatedProfile = farmerProfileService.updateProfile(user, request);
        return ResponseEntity.ok(ApiResponse.success(updatedProfile, "Cập nhật thông tin profile thành công"));
    }

    /**
     * Thay đổi mật khẩu của nông dân
     * 
     * @param user    Thông tin người dùng hiện tại (được xác thực)
     * @param request Thông tin mật khẩu cũ và mới
     * @return Thông báo thành công hoặc thất bại
     */
    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody ChangePasswordRequest request) {
        boolean result = farmerProfileService.changePassword(user, request);
        if (result) {
            return ResponseEntity.ok(ApiResponse.success(null, "Thay đổi mật khẩu thành công"));
        } else {
            return ResponseEntity.ok(ApiResponse.error("Thay đổi mật khẩu thất bại"));
        }
    }

    /**
     * Cập nhật ảnh đại diện của nông dân
     * 
     * @param user      Thông tin người dùng hiện tại (được xác thực)
     * @param imageFile File ảnh đại diện mới
     * @return URL của ảnh đại diện sau khi cập nhật
     */
    @PostMapping(value = "/update-avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<Map<String, String>>> updateProfileImage(
            @AuthenticationPrincipal User user,
            @RequestParam("image") MultipartFile imageFile) {
        String imageUrl = farmerProfileService.updateProfileImage(user, imageFile);

        Map<String, String> response = new HashMap<>();
        response.put("imageUrl", imageUrl);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Cập nhật ảnh đại diện thành công"));
    }
}