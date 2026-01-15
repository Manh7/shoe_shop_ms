package com.ducmanh.product_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDetailResponse {
    private String orderId;
    private String productId;
    private int quantity;
    private Double pricePerUnit;
    private Double totalPrice;
}
