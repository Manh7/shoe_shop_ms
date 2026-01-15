package com.ducmanh.user_service.mapper;

import com.ducmanh.user_service.dto.request.PermissionRequest;
import com.ducmanh.user_service.dto.response.PermissionResponse;
import com.ducmanh.user_service.entity.Permission;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    Permission toPermission(PermissionRequest request);

    PermissionResponse toPermissionResponse(Permission permission);
}
