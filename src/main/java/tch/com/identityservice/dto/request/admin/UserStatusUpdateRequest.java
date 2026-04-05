package tch.com.identityservice.dto.request.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.User.AccountStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserStatusUpdateRequest {

    @NotNull(message = "ID người dùng không được để trống")
    private Integer userId;

    @NotNull(message = "Trạng thái không được để trống")
    private AccountStatus status;

    private String reason; // Lý do khóa/mở khóa tài khoản
}