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
public class UserListResponse {
    private List<UserItem> users;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserItem {
        private Integer id;
        private String username;
        private String email;
        private String fullName;
        private String phone;
        private UserRole role;
        private AccountStatus status;
        private LocalDateTime createdAt;
    }
}