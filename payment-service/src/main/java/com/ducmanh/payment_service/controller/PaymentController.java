package com.ducmanh.payment_service.controller;

import com.ducmanh.payment_service.dto.ApiResponse;
import com.ducmanh.payment_service.dto.request.CreateVnpayPaymentRequest;
import com.ducmanh.payment_service.dto.request.PaymentRequest;
import com.ducmanh.payment_service.dto.response.CreateVnpayPaymentResponse;
import com.ducmanh.payment_service.dto.response.PaymentResponse;
import com.ducmanh.payment_service.dto.response.VnpayReturnResponse;
import com.ducmanh.payment_service.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ApiResponse<CreateVnpayPaymentResponse> createPayment(@RequestBody CreateVnpayPaymentRequest request){
        return ApiResponse.<CreateVnpayPaymentResponse>builder()
                .result(paymentService.createVnpayPaymentUrl(request))
                .build();
    }

    @GetMapping("/return")
    public ApiResponse<VnpayReturnResponse> handleReturn(HttpServletRequest request) {

        Map<String, String> params = new HashMap<>();
        request.getParameterMap().forEach((k, v) -> {
            if (v != null && v.length > 0) params.put(k, v[0]);
        });

        VnpayReturnResponse res = paymentService.processReturn(params);
        return ApiResponse.<VnpayReturnResponse>builder()
                .result(res)
                .build();
    }

//    @GetMapping("/ipn")
//    public ResponseEntity<VnpayIpnResponse> ipnGet(HttpServletRequest request) {
//        Map<String, String> params = new HashMap<>();
//        request.getParameterMap().forEach((k, v) -> {
//            if (v != null && v.length > 0) params.put(k, v[0]);
//        });
//        return ResponseEntity.ok(vnpayIpnService.processIpn(params));
//    }
//
//    @PostMapping("/ipn")
//    public ResponseEntity<VnpayIpnResponse> ipnPost(HttpServletRequest request) {
//        Map<String, String> params = new HashMap<>();
//        request.getParameterMap().forEach((k, v) -> {
//            if (v != null && v.length > 0) params.put(k, v[0]);
//        });
//        return ResponseEntity.ok(vnpayIpnService.processIpn(params));
//    }



}
