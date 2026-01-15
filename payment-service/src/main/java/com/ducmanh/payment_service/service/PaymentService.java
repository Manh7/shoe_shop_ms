package com.ducmanh.payment_service.service;

import com.ducmanh.payment_service.dto.request.CreateVnpayPaymentRequest;
import com.ducmanh.payment_service.dto.response.CreateVnpayPaymentResponse;
import com.ducmanh.payment_service.dto.response.VnpayReturnResponse;

import java.util.Map;

public interface PaymentService {
    CreateVnpayPaymentResponse createVnpayPaymentUrl(CreateVnpayPaymentRequest req);
    VnpayReturnResponse processReturn(Map<String, String> params);
}
