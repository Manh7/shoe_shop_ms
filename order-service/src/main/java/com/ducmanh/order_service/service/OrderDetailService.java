package com.ducmanh.order_service.service;

import com.ducmanh.order_service.dto.request.OrderDetailRequest;
import com.ducmanh.order_service.dto.response.OrderDetailResponse;
import com.ducmanh.order_service.entity.OrderDetail;

public interface OrderDetailService {
    OrderDetailResponse create(OrderDetailRequest orderDetailRequest);

    OrderDetailResponse getById(String id);
}
