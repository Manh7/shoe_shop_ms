package com.ducmanh.user_service.mapper;

import com.ducmanh.user_service.dto.request.UserCreationRequest;
import com.ducmanh.user_service.dto.request.UserUpdateRequest;
import com.ducmanh.user_service.dto.response.UserResponse;
import com.ducmanh.user_service.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserMapper {
    User toUser(UserCreationRequest request);

    UserResponse toUserResponse(User user);

    @Mapping(target = "roles", ignore = true)
    void updateUser(@MappingTarget User user, UserUpdateRequest request);
}
