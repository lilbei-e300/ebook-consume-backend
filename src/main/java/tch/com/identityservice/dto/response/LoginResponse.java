package tch.com.identityservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.User;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String refreshToken;
    private UserResponse user;
    private boolean requireOtp; // Cho biết có cần xác thực hai lớp không
    private long expiresIn; // Thời gian sống của token (tính bằng giây)
}