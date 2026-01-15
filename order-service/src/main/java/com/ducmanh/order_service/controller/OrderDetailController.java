package com.ducmanh.order_service.controller;

import com.ducmanh.order_service.dto.ApiResponse;
import com.ducmanh.order_service.dto.request.OrderDetailRequest;
import com.ducmanh.order_service.dto.response.OrderDetailResponse;
import com.ducmanh.order_service.service.OrderDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/order-detail")
@RequiredArgsConstructor
public class OrderDetailController {
    private final OrderDetailService orderDetailService;

    @PostMapping
    public ApiResponse<OrderDetailResponse> create(@RequestBody OrderDetailRequest request){

        return ApiResponse.<OrderDetailResponse>builder()
                .result( orderDetailService.create(request))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderDetailResponse> getById(@PathVariable String id){
        return ApiResponse.<OrderDetailResponse>builder()
                .result(orderDetailService.getById(id))
                .build();
    }

}
