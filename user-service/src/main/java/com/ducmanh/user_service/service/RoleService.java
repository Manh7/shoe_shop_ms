package com.ducmanh.user_service.service;

import com.ducmanh.user_service.dto.request.RoleRequest;
import com.ducmanh.user_service.dto.response.RoleResponse;

import java.util.List;

public interface RoleService {
    RoleResponse create (RoleRequest request);
    List<RoleResponse> getAll();
    void delete (String role);
}
