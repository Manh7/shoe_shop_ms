package com.ducmanh.payment_service.dto.response;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateVnpayPaymentResponse {
    private String paymentId;
    private String transactionId;
    private String vnpTxnRef;
    private String payUrl;
    private String status; // PENDING
}
