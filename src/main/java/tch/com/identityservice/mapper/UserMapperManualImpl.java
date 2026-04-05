package tch.com.identityservice.mapper;

import org.springframework.stereotype.Component;
import tch.com.identityservice.dto.request.UserCreationRequest;
import tch.com.identityservice.dto.request.UserUpdateRequest;
import tch.com.identityservice.dto.response.UserResponse;
import tch.com.identityservice.entity.User;

import java.time.LocalDateTime;

@Component
public class UserMapperManualImpl implements UserMapper {

    @Override
    public User toUser(UserCreationRequest request) {
        if (request == null) {
            return null;
        }

        User.UserBuilder user = User.builder();

        user.username(request.getUsername());
        user.email(request.getEmail());
        user.password(request.getPassword());
        user.fullName("");
        user.role(User.UserRole.farmer);
        user.status(User.AccountStatus.pending);
        user.createdAt(LocalDateTime.now());
        user.updatedAt(LocalDateTime.now());

        return user.build();
    }

    @Override
    public UserResponse toUserResponse(User user) {
        if (user == null) {
            return null;
        }

        return UserResponse.builder()
                .id(user.getId() != null ? user.getId().toString() : null)
                .username(user.getUsername())
                .email(user.getEmail())
                .password(user.getPassword())
                .role(user.getRole())
                .build();
    }

    @Override
    public void updateUser(User user, UserUpdateRequest request) {
        if (user == null || request == null) {
            return;
        }

        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
    }

    @Override
    public void updateUserAdmin(User user, tch.com.identityservice.dto.request.admin.UserUpdateRequest request) {
        if (user == null || request == null) {
            return;
        }
    }
}