package com.ducmanh.order_service.httpClient;

import com.ducmanh.order_service.dto.ApiResponse;
import com.ducmanh.order_service.dto.response.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service", url="http://localhost:8080/user")
public interface UserClient {
    @GetMapping(value = "/users/{userId}")
    ApiResponse<UserResponse> getUser(@PathVariable String userId);
}
