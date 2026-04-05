package tch.com.identityservice.service.interfaces;

import tch.com.identityservice.dto.request.AuthenticationRequest;
import tch.com.identityservice.dto.request.IntrospectRequest;
import tch.com.identityservice.dto.request.LoginRequest;
import tch.com.identityservice.dto.request.LogoutRequest;
import tch.com.identityservice.dto.request.RegisterRequest;
import tch.com.identityservice.dto.response.AuthenticationReponse;
import tch.com.identityservice.dto.response.IntrospectReponse;
import tch.com.identityservice.dto.response.LoginResponse;
import tch.com.identityservice.dto.response.UserResponse;

public interface AuthenticationService {
    LoginResponse login(LoginRequest request);

    boolean logout(LogoutRequest request);

    boolean validateToken(String token);

    String getUsernameFromToken(String token);

    // Thêm các phương thức từ AuthenticationService cũ
    AuthenticationReponse authenticate(AuthenticationRequest request);

    IntrospectReponse introspect(IntrospectRequest request);

    UserResponse register(RegisterRequest request);
}