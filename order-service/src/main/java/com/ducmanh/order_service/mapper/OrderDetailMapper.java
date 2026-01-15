package com.ducmanh.order_service.mapper;

import com.ducmanh.order_service.dto.request.OrderDetailRequest;
import com.ducmanh.order_service.dto.response.OrderDetailResponse;
import com.ducmanh.order_service.entity.OrderDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface OrderDetailMapper {
    @Mapping(target = "order",ignore = true)
    OrderDetail toOrderDetail(OrderDetailRequest orderDetailRequest);
    OrderDetailResponse toOrderDetailResponse(OrderDetail orderDetail);
    void updateOrderDetail(@MappingTarget OrderDetail orderDetail , OrderDetailRequest orderDetailRequest);
}
