package com.ducmanh.order_service.mapper;

import com.ducmanh.order_service.dto.request.OrderRequest;
import com.ducmanh.order_service.dto.response.OrderResponse;
import com.ducmanh.order_service.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    @Mapping(target = "orderDetails" ,ignore = true)
    Order toOrder(OrderRequest orderRequest) ;

    OrderResponse toOrderResponse(Order order);
}
