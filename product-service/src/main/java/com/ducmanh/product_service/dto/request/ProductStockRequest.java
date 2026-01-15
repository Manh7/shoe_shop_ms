package com.ducmanh.product_service.dto.request;

import com.ducmanh.product_service.dto.response.OrderDetailResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductStockRequest {
    private List<OrderDetailResponse> orderDetailResponses;
}
