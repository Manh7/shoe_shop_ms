package com.ducmanh.payment_service.httpClient;

import com.ducmanh.payment_service.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "product-service",  url="http://localhost:8081/product")
public interface ProductClient {
    @PutMapping("products/reduce-stock/{orderId}")
    ApiResponse<Boolean> reduceProductStock(@PathVariable String orderId);
}
