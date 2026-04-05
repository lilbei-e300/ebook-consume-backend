package tch.com.identityservice.dto.request.admin;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.User.AccountStatus;
import tch.com.identityservice.entity.User.UserRole;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserSearchRequest {
    private String keyword; // Tìm kiếm theo username, email, fullName
    private UserRole role;
    private AccountStatus status;
    private String sortBy = "createdAt"; // Mặc định sắp xếp theo ngày tạo
    private String sortDirection = "desc"; // Mặc định sắp xếp giảm dần
    private int page = 0;
    private int size = 10;
}