package tch.com.identityservice.service.interfaces;

import org.springframework.data.domain.Page;
import tch.com.identityservice.dto.request.admin.UserSearchRequest;
import tch.com.identityservice.dto.request.admin.UserUpdateRequest;
import tch.com.identityservice.dto.response.admin.UserDetailResponse;
import tch.com.identityservice.dto.response.admin.UserListResponse;
import tch.com.identityservice.entity.User;

public interface AdminUserService {

    // Lấy danh sách người dùng với phân trang và tìm kiếm
    UserListResponse getUsers(UserSearchRequest request);

    // Lấy thông tin chi tiết của một người dùng
    UserDetailResponse getUserDetail(Integer userId);

    // Cập nhật trạng thái người dùng (phê duyệt, khóa, mở khóa)
    void updateUserStatus(Integer userId, User.AccountStatus newStatus, User admin);

    // Cập nhật thông tin người dùng
    void updateUserInfo(UserUpdateRequest request);

    // Kiểm tra quyền admin
    boolean isAdmin(User user);
}