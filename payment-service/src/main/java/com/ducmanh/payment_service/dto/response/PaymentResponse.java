package com.ducmanh.payment_service.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponse {
    private String paymentId;
    private String orderId;
    private String paymentMethod;
    private String paymentStatus;
    private int orderCode;
    private LocalDateTime createdAt;
    private String checkoutUrl;
}
