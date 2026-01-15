package com.ducmanh.order_service.controller;

import com.ducmanh.order_service.dto.ApiResponse;
import com.ducmanh.order_service.dto.request.OrderRequest;
import com.ducmanh.order_service.dto.request.StatusRequest;
import com.ducmanh.order_service.dto.response.OrderResponse;
import com.ducmanh.order_service.entity.Order;
import com.ducmanh.order_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;


    @PostMapping
    public ApiResponse<OrderResponse> createOrder(@RequestBody OrderRequest request){
        return ApiResponse.<OrderResponse>builder()
                .result(orderService.createOrder1(request))
                .build();
    }

    @GetMapping("/{orderId}")
    public ApiResponse<OrderResponse> getOrderById(@PathVariable String orderId){
        return ApiResponse.<OrderResponse>builder()
                .result(orderService.getById(orderId))
                .build();
    }

    @GetMapping
    public ApiResponse<Page<OrderResponse>> getAll(@RequestParam int pageNumber, @RequestParam int pageSize){
        Page<OrderResponse> ordersPage = orderService.getAll(pageNumber, pageSize);
        return ApiResponse.<Page<OrderResponse>>builder()
                .result(ordersPage)
                .build();
    }

    @GetMapping("/payment-method/{orderId}")
    public ApiResponse<OrderResponse> updateStatusByPaymentMethod(@PathVariable String orderId ,@RequestParam String paymentMethod ){

        return ApiResponse.<OrderResponse>builder()
                .result(orderService.confirmPaymentMethod(orderId,paymentMethod))
                .build();
    }

    @PostMapping("/update-status/{orderId}")
    ApiResponse<Void> updateOrderStatus(@PathVariable String orderId, @RequestBody StatusRequest request){
        orderService.updateOrderStatus(orderId,request);
        return ApiResponse.<Void>builder()
                .build();
    }
}
