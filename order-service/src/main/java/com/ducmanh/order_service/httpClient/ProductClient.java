package com.ducmanh.order_service.httpClient;

import com.ducmanh.order_service.dto.ApiResponse;
import com.ducmanh.order_service.dto.response.ProductResponse;
import com.ducmanh.order_service.dto.response.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service", url="http://localhost:8081/product")
public interface ProductClient {
    @GetMapping(value = "/products/{productId}")
    ApiResponse<ProductResponse> getProductById(@PathVariable String productId);
}
