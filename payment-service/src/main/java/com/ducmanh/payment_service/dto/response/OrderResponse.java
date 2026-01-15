package com.ducmanh.payment_service.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderResponse {
    private String orderId;
    private String userId;
    private LocalDateTime orderDate;
    private String status;
    private int totalAmount;
    private List<OrderDetailResponse> orderDetails;
    private String paymentMethod;
}
