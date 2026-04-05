package tch.com.identityservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.constants.ApiPaths;
import tch.com.identityservice.dto.request.*;
import tch.com.identityservice.dto.response.AuthenticationReponse;
import tch.com.identityservice.dto.response.IntrospectReponse;
import tch.com.identityservice.dto.response.LoginResponse;
import tch.com.identityservice.dto.response.UserResponse;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.AppException;
import tch.com.identityservice.exception.ErrorCode;
import tch.com.identityservice.repository.UserRepository;
import tch.com.identityservice.service.interfaces.AuthenticationService;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping(ApiPaths.AUTH_BASE)
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
public class AuthenticationController {

    AuthenticationService authenticationService;
    UserRepository userRepository;
    PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse loginResponse = authenticationService.login(request);

        ApiResponse<LoginResponse> response = new ApiResponse<>();
        response.setCode(200);
        response.setMessage("Đăng nhập thành công");
        response.setData(loginResponse);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Boolean>> logout(@Valid @RequestBody LogoutRequest request) {
        boolean result = authenticationService.logout(request);

        ApiResponse<Boolean> response = new ApiResponse<>();
        response.setCode(200);
        response.setMessage("Đăng xuất thành công");
        response.setData(result);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/token")
    public ApiResponse<AuthenticationReponse> authenticate(@RequestBody AuthenticationRequest request) {
        var result = authenticationService.authenticate(request);

        return ApiResponse.<AuthenticationReponse>builder()
                .code(200)
                .data(result)
                .build();
    }

    @PostMapping(ApiPaths.AUTH_INTROSPECT)
    public ResponseEntity<ApiResponse<Boolean>> introspect(@RequestBody IntrospectRequest request) {
        boolean isValid = authenticationService.validateToken(request.getToken());

        ApiResponse<Boolean> response = new ApiResponse<>();
        response.setCode(200);
        response.setMessage(isValid ? "Token hợp lệ" : "Token không hợp lệ");
        response.setData(isValid);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/introspect-old")
    public ApiResponse<IntrospectReponse> introspectOld(@RequestBody IntrospectRequest request) {
        var result = authenticationService.introspect(request);
        return ApiResponse.<IntrospectReponse>builder()
                .data(result)
                .build();
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentUser(@AuthenticationPrincipal User currentUser) {
        Map<String, Object> userData = new HashMap<>();

        if (currentUser != null) {
            userData.put("id", currentUser.getId());
            userData.put("username", currentUser.getUsername());
            userData.put("email", currentUser.getEmail());
            userData.put("fullName", currentUser.getFullName());
            userData.put("role", currentUser.getRole());
            userData.put("status", currentUser.getStatus());
        }

        ApiResponse<Map<String, Object>> response = new ApiResponse<>();
        response.setCode(200);
        response.setMessage("Thông tin người dùng hiện tại");
        response.setData(userData);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/init-admin")
    public ResponseEntity<ApiResponse<Map<String, Object>>> initAdminAccount() {
        Map<String, Object> result = new HashMap<>();

        // Kiểm tra xem đã có tài khoản admin chưa
        Optional<User> existingAdmin = userRepository.findByEmail("admin@example.com");

        if (existingAdmin.isPresent()) {
            result.put("status", "exists");
            result.put("message", "Tài khoản admin đã tồn tại");
            result.put("admin", existingAdmin.get().getUsername());
        } else {
            // Tạo tài khoản admin mới
            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("Admin@123"))
                    .email("admin@example.com")
                    .fullName("Administrator")
                    .role(User.UserRole.admin)
                    .status(User.AccountStatus.active)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            userRepository.save(admin);

            result.put("status", "created");
            result.put("message", "Tài khoản admin đã được tạo");
            result.put("admin", admin.getUsername());
            result.put("password", "Admin@123");
        }

        ApiResponse<Map<String, Object>> response = new ApiResponse<>();
        response.setCode(200);
        response.setMessage("Khởi tạo tài khoản admin");
        response.setData(result);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse userResponse = authenticationService.register(request);

        ApiResponse<UserResponse> response = new ApiResponse<>();
        response.setCode(201);
        response.setMessage("Đăng ký tài khoản thành công");
        response.setData(userResponse);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
