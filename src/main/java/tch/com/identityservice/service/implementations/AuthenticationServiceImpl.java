package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tch.com.identityservice.dto.request.AuthenticationRequest;
import tch.com.identityservice.dto.request.IntrospectRequest;
import tch.com.identityservice.dto.request.LoginRequest;
import tch.com.identityservice.dto.request.LogoutRequest;
import tch.com.identityservice.dto.request.RegisterRequest;
import tch.com.identityservice.dto.response.AuthenticationReponse;
import tch.com.identityservice.dto.response.IntrospectReponse;
import tch.com.identityservice.dto.response.LoginResponse;
import tch.com.identityservice.dto.response.UserResponse;
import tch.com.identityservice.entity.BlacklistedToken;
import tch.com.identityservice.entity.SystemLog;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.AppException;
import tch.com.identityservice.exception.ErrorCode;
import tch.com.identityservice.mapper.UserMapper;
import tch.com.identityservice.repository.BlacklistedTokenRepository;
import tch.com.identityservice.repository.SystemLogRepository;
import tch.com.identityservice.repository.UserRepository;
import tch.com.identityservice.service.interfaces.AuthenticationService;
import tch.com.identityservice.utils.JwtUtils;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
public class AuthenticationServiceImpl implements AuthenticationService {

    UserRepository userRepository;
    PasswordEncoder passwordEncoder;
    JwtUtils jwtUtils;
    UserMapper userMapper;
    SystemLogRepository systemLogRepository;
    BlacklistedTokenRepository blacklistedTokenRepository;

    // Map để theo dõi số lần đăng nhập thất bại
    private static final Map<String, Integer> failedLoginAttempts = new HashMap<>();
    private static final Map<String, LocalDateTime> accountLockTime = new HashMap<>();
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_TIME_MINUTES = 15;

    @Override
    public LoginResponse login(LoginRequest request) {
        // Kiểm tra xem tài khoản có bị khóa tạm thời không
        if (isAccountLocked(request.getUsernameOrEmail())) {
            throw new AppException(ErrorCode.ACCOUNT_TEMPORARILY_LOCKED);
        }

        // Tìm user theo username hoặc email
        User user = userRepository.findByUsernameOrEmail(request.getUsernameOrEmail())
                .orElseThrow(() -> {
                    incrementFailedAttempts(request.getUsernameOrEmail());
                    return new AppException(ErrorCode.INVALID_CREDENTIALS);
                });

        // Kiểm tra trạng thái tài khoản
        if (user.getStatus() == User.AccountStatus.pending) {
            throw new AppException(ErrorCode.ACCOUNT_NOT_VERIFIED);
        }
        if (user.getStatus() == User.AccountStatus.locked) {
            throw new AppException(ErrorCode.USER_DEACTIVATED);
        }

        // Kiểm tra mật khẩu
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            incrementFailedAttempts(request.getUsernameOrEmail());
            throw new AppException(ErrorCode.INVALID_CREDENTIALS);
        }

        // Reset số lần đăng nhập thất bại
        resetFailedAttempts(request.getUsernameOrEmail());

        // Cập nhật thời gian đăng nhập cuối
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        // Tạo token
        String token = jwtUtils.generateToken(user.getUsername());

        // Ghi log đăng nhập thành công
        SystemLog log = SystemLog.builder()
                .user(user)
                .action("LOGIN")
                .message("Đăng nhập thành công từ IP: " + "IP_ADDRESS") // Cần bổ sung lấy IP từ request
                .logLevel("INFO")
                .source("AUTH")
                .timestamp(LocalDateTime.now())
                .build();
        systemLogRepository.save(log);

        // Tạo response
        UserResponse userResponse = userMapper.toUserResponse(user);
        return LoginResponse.builder()
                .token(token)
                .user(userResponse)
                .expiresIn(jwtUtils.getExpiration())
                .build();
    }

    @Override
    public boolean logout(LogoutRequest request) {
        String token = request.getToken();

        // Kiểm tra token có hợp lệ không
        if (!jwtUtils.validateToken(token)) {
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        // Kiểm tra token đã bị blacklist chưa
        if (blacklistedTokenRepository.existsByToken(token)) {
            return true; // Token đã bị blacklist, coi như đăng xuất thành công
        }

        // Lấy username từ token
        String username = jwtUtils.getUsernameFromToken(token);

        // Tìm user
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USERNAME_NOT_EXISTS));

        // Lưu token vào blacklist
        BlacklistedToken blacklistedToken = BlacklistedToken.builder()
                .token(token)
                .user(user)
                .expiryDate(jwtUtils.getExpiryDateFromToken(token))
                .build();

        blacklistedTokenRepository.save(blacklistedToken);

        // Ghi log đăng xuất
        SystemLog log = SystemLog.builder()
                .user(user)
                .action("LOGOUT")
                .message("Đăng xuất thành công từ IP: " + "IP_ADDRESS") // Cần bổ sung lấy IP từ request
                .logLevel("INFO")
                .source("AUTH")
                .timestamp(LocalDateTime.now())
                .build();
        systemLogRepository.save(log);

        return true;
    }

    @Override
    public boolean validateToken(String token) {
        // Kiểm tra token có trong blacklist không
        if (blacklistedTokenRepository.existsByToken(token)) {
            return false;
        }

        return jwtUtils.validateToken(token);
    }

    @Override
    public String getUsernameFromToken(String token) {
        return jwtUtils.getUsernameFromToken(token);
    }

    @Override
    public AuthenticationReponse authenticate(AuthenticationRequest request) {
        var token = jwtUtils.generateToken(request.getUsername());
        return AuthenticationReponse.builder()
                .token(token)
                .build();
    }

    @Override
    public IntrospectReponse introspect(IntrospectRequest request) {
        try {
            var isValid = jwtUtils.validateToken(request.getToken());
            return IntrospectReponse.builder()
                    .active(isValid)
                    .build();
        } catch (Exception e) {
            return IntrospectReponse.builder()
                    .active(false)
                    .build();
        }
    }

    @Override
    public UserResponse register(RegisterRequest request) {
        // Kiểm tra username đã tồn tại chưa
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AppException(ErrorCode.USERNAME_ALREADY_EXISTS);
        }

        // Kiểm tra email đã tồn tại chưa
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        // Tạo user mới
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .fullName(request.getFullName())
                .phone(request.getPhone())
                .address(request.getAddress())
                .role(request.getRole())
                .status(User.AccountStatus.pending)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // Lưu user vào database
        user = userRepository.save(user);

        // Ghi log đăng ký
        SystemLog log = SystemLog.builder()
                .user(user)
                .action("REGISTER")
                .message("Đăng ký tài khoản thành công")
                .logLevel("INFO")
                .source("AUTH")
                .timestamp(LocalDateTime.now())
                .build();
        systemLogRepository.save(log);

        // Trả về thông tin user
        return userMapper.toUserResponse(user);
    }

    private boolean isAccountLocked(String email) {
        LocalDateTime lockTime = accountLockTime.get(email);
        if (lockTime != null) {
            if (LocalDateTime.now().isBefore(lockTime.plusMinutes(LOCK_TIME_MINUTES))) {
                return true;
            } else {
                // Hết thời gian khóa
                accountLockTime.remove(email);
                failedLoginAttempts.remove(email);
                return false;
            }
        }
        return false;
    }

    private void incrementFailedAttempts(String email) {
        int attempts = failedLoginAttempts.getOrDefault(email, 0) + 1;
        failedLoginAttempts.put(email, attempts);

        // Nếu đạt ngưỡng, khóa tài khoản
        if (attempts >= MAX_FAILED_ATTEMPTS) {
            accountLockTime.put(email, LocalDateTime.now());
        }
    }

    private void resetFailedAttempts(String email) {
        failedLoginAttempts.remove(email);
        accountLockTime.remove(email);
    }
}