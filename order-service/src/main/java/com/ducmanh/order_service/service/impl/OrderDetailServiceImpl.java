package com.ducmanh.order_service.service.impl;

import com.ducmanh.order_service.dto.request.OrderDetailRequest;
import com.ducmanh.order_service.dto.response.OrderDetailResponse;
import com.ducmanh.order_service.entity.OrderDetail;
import com.ducmanh.order_service.exception.AppException;
import com.ducmanh.order_service.mapper.OrderDetailMapper;
import com.ducmanh.order_service.repository.OrderDetailRepository;
import com.ducmanh.order_service.service.OrderDetailService;
import com.ducmanh.order_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderDetailServiceImpl implements OrderDetailService {
    private final OrderDetailRepository orderDetailRepository;
    private final OrderDetailMapper orderDetailMapper;

    @Override
    public OrderDetailResponse create(OrderDetailRequest request) {
        OrderDetail orderDetail = orderDetailMapper.toOrderDetail(request);
        orderDetail = orderDetailRepository.save(orderDetail);
        return orderDetailMapper.toOrderDetailResponse(orderDetail);
    }

    @Override
    public OrderDetailResponse getById(String id) {
        OrderDetail orderDetail = orderDetailRepository.findByOrOrderDetailId(id);
        OrderDetailResponse orderDetailResponse = orderDetailMapper.toOrderDetailResponse(orderDetail);
        orderDetailResponse.setOrderId(orderDetail.getOrder().getOrderId());
        return orderDetailResponse;

    }


}
