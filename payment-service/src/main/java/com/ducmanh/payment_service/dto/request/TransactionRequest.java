package com.ducmanh.payment_service.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionRequest {
    private String transactionId;
    private String paymentId;
    private String transactionCode;
    private int amount;
    private String transactionStatus;
    private String paymentMethod;
}
