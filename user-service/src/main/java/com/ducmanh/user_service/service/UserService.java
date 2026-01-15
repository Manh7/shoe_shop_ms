package com.ducmanh.user_service.service;

import com.ducmanh.user_service.dto.request.UserCreationRequest;
import com.ducmanh.user_service.dto.request.UserUpdateRequest;
import com.ducmanh.user_service.dto.response.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse createUser(UserCreationRequest request);
    List<UserResponse> getUsers();
    UserResponse getMyInfo();
    UserResponse getUser(String id);
    UserResponse updateUser(String id, UserUpdateRequest request);
    void deleteUser(String id);
}
