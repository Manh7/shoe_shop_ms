package com.ducmanh.payment_service.httpClient;

import com.ducmanh.payment_service.dto.ApiResponse;
import com.ducmanh.payment_service.dto.response.OrderResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "order-service", url="http://localhost:8082/order")
public interface OrderClient {
    @GetMapping("/orders/{orderId}")
    ApiResponse<OrderResponse> getOrderById(@PathVariable String orderId);


}
