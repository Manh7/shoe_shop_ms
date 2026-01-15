package com.ducmanh.order_service.dto.request;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailRequest {
    private String orderId;
    private String productId;
    private int quantity;
    private int pricePerUnit;
    private int totalPrice;
}
