package tch.com.identityservice.service.interfaces;

import org.springframework.web.multipart.MultipartFile;
import tch.com.identityservice.dto.request.farmer.ChangePasswordRequest;
import tch.com.identityservice.dto.request.farmer.UpdateFarmerProfileRequest;
import tch.com.identityservice.dto.response.farmer.FarmerProfileResponse;
import tch.com.identityservice.entity.User;

public interface FarmerProfileService {

    /**
     * Lấy thông tin profile của nông dân hiện tại
     * 
     * @param farmer Người dùng hiện tại (nông dân)
     * @return Thông tin profile của nông dân
     */
    FarmerProfileResponse getProfile(User farmer);

    /**
     * Cập nhật thông tin profile của nông dân
     * 
     * @param farmer  Người dùng hiện tại (nông dân)
     * @param request Thông tin cần cập nhật
     * @return Thông tin profile sau khi cập nhật
     */
    FarmerProfileResponse updateProfile(User farmer, UpdateFarmerProfileRequest request);

    /**
     * Thay đổi mật khẩu của nông dân
     * 
     * @param farmer  Người dùng hiện tại (nông dân)
     * @param request Thông tin mật khẩu cũ và mới
     * @return true nếu thay đổi thành công, false nếu thất bại
     */
    boolean changePassword(User farmer, ChangePasswordRequest request);

    /**
     * Cập nhật ảnh đại diện của nông dân
     * 
     * @param farmer    Người dùng hiện tại (nông dân)
     * @param imageFile File ảnh đại diện mới
     * @return URL của ảnh đại diện sau khi cập nhật
     */
    String updateProfileImage(User farmer, MultipartFile imageFile);

    /**
     * Lấy lịch sử cập nhật thông tin của nông dân
     * 
     * @param farmer Người dùng hiện tại (nông dân)
     * @return Danh sách lịch sử cập nhật
     */
    // List<ProfileUpdateHistoryResponse> getUpdateHistory(User farmer);
    // Tạm thời chưa triển khai vì cần thêm entity lưu lịch sử cập nhật
}