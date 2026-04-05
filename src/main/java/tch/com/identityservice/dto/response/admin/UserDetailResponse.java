package tch.com.identityservice.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.User.AccountStatus;
import tch.com.identityservice.entity.User.UserRole;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDetailResponse {
    private Integer id;
    private String username;
    private String email;
    private String fullName;
    private String phone;
    private String address;
    private UserRole role;
    private AccountStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Thông tin bổ sung dựa trên vai trò
    private FarmerInfo farmerInfo;
    private TransporterInfo transporterInfo;

    // Thông tin hoạt động gần đây
    private List<UserActivityLog> recentActivities;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FarmerInfo {
        private String farmName;
        private String farmAddress;
        private String certification;
        private String bio;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransporterInfo {
        private String companyName;
        private String contactInfo;
        private String status;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserActivityLog {
        private String action;
        private String details;
        private LocalDateTime timestamp;
    }
}