package com.ducmanh.payment_service.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class VnpayReturnResponse {
    boolean validSignature;
    String paymentId;
    String transactionId;
    String orderId;

    String vnpTxnRef;
    String vnpResponseCode;
    String vnpTransactionStatus;

    String paymentStatus;      // PENDING / SUCCESS / FAILED / CANCELLED (tùy policy)
    String transactionStatus;  // SUCCESS / FAILED / CANCELLED / UNKNOWN
    String message;
}
