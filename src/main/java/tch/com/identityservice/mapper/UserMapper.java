package tch.com.identityservice.mapper;

import tch.com.identityservice.dto.request.UserCreationRequest;
import tch.com.identityservice.dto.request.UserUpdateRequest;
import tch.com.identityservice.dto.response.UserResponse;
import tch.com.identityservice.entity.User;

public interface UserMapper {
    User toUser(UserCreationRequest request);

    UserResponse toUserResponse(User user);

    void updateUser(User user, UserUpdateRequest request);

    void updateUserAdmin(User user, tch.com.identityservice.dto.request.admin.UserUpdateRequest request);
}
