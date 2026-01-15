package com.ducmanh.order_service.service;

import com.ducmanh.order_service.dto.request.OrderRequest;
import com.ducmanh.order_service.dto.request.StatusRequest;
import com.ducmanh.order_service.dto.response.OrderResponse;
import org.springframework.data.domain.Page;

public interface OrderService {
    OrderResponse createOrder(OrderRequest request) ;
    OrderResponse createOrder1(OrderRequest request) ;

    OrderResponse getById(String orderId);
    Page<OrderResponse> getAll(int pageNumber, int pageSize);

    OrderResponse confirmPaymentMethod(String orderId, String paymentMethod);

    void updateOrderStatus(String orderId, StatusRequest request);
}
