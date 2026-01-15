package com.ducmanh.payment_service.dto.response;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailResponse {
    private String orderId;
    private String productId;
    private int quantity;
    private int pricePerUnit;
    private int totalPrice;
}
