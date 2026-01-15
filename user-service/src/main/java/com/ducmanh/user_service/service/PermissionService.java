package com.ducmanh.user_service.service;

import com.ducmanh.user_service.dto.request.PermissionRequest;
import com.ducmanh.user_service.dto.response.PermissionResponse;

import java.util.List;

public interface PermissionService {
    PermissionResponse create(PermissionRequest request);
    List<PermissionResponse> getAll();
    void delete(String permission);
}
