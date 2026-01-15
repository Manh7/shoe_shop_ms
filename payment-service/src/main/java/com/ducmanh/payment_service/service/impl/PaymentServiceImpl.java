package com.ducmanh.payment_service.service.impl;

import com.ducmanh.payment_service.configuration.VnpayConfig;
import com.ducmanh.payment_service.configuration.VnpayUtils;
import com.ducmanh.payment_service.dto.ApiResponse;
import com.ducmanh.payment_service.dto.request.CreateVnpayPaymentRequest;
import com.ducmanh.payment_service.dto.response.CreateVnpayPaymentResponse;
import com.ducmanh.payment_service.dto.response.OrderResponse;
import com.ducmanh.payment_service.dto.response.VnpayReturnResponse;
import com.ducmanh.payment_service.entity.Payment;
import com.ducmanh.payment_service.entity.Transaction;
import com.ducmanh.payment_service.httpClient.OrderClient;
import com.ducmanh.payment_service.repository.PaymentRepository;
import com.ducmanh.payment_service.repository.TransactionRepository;
import com.ducmanh.payment_service.service.PaymentService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.ducmanh.payment_service.configuration.VnpayUtils.hmacSHA512;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final TransactionRepository transactionRepository;
    private final VnpayConfig vnpayConfig;
    private final OrderClient orderClient;

    @Override
    @Transactional
    public CreateVnpayPaymentResponse createVnpayPaymentUrl(CreateVnpayPaymentRequest req) {

        // 1) Validate input
        if (req.getOrderId() == null || req.getOrderId().isBlank()) {
            throw new IllegalArgumentException("orderId is required");
        }

        ApiResponse<OrderResponse> order = orderClient.getOrderById(req.getOrderId());

        // 2) Idempotent (tùy chọn): nếu order đã có payment VNPAY đang PENDING thì tái sử dụng
        Payment payment = paymentRepository.findByOrderIdAndPaymentMethod(req.getOrderId(), "VNPAY")
                .filter(p -> "PENDING".equals(p.getPaymentStatus()))
                .orElseGet(() -> {
                    Payment p = Payment.builder()
                            .orderId(req.getOrderId())
                            .paymentMethod("VNPAY")
                            .paymentStatus("PENDING")
                            .amount(order.getResult().getTotalAmount())
                            .currency("VND")
                            .createdAt(LocalDateTime.now())
                            .updatedAt(LocalDateTime.now())
                            .build();
                    return paymentRepository.save(p);
                });

        // 3) Tạo transaction attempt
        String vnpTxnRef = generateTxnRef(payment.getPaymentId());
        Transaction tx = Transaction.builder()
                .payment(payment)
                .provider("VNPAY")
                .status("INIT")
                .amount(payment.getAmount())
                .vnpTxnRef(vnpTxnRef)
                .secureHashValid(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        tx = transactionRepository.save(tx);

        // 4) Build params VNPay
        Map<String, String> params = new HashMap<>();
        params.put("vnp_Version", "2.1.0");
        params.put("vnp_Command", "pay");
        params.put("vnp_TmnCode", vnpayConfig.getTmnCode());
        params.put("vnp_TxnRef", vnpTxnRef);
        params.put("vnp_OrderInfo", buildOrderInfo(req.getOrderId()));
        params.put("vnp_OrderType", "other");
        params.put("vnp_Amount", String.valueOf(payment.getAmount() * 100)); // VNPay dùng *100
        params.put("vnp_CurrCode", "VND");
        params.put("vnp_Locale", "vn");
        params.put("vnp_ReturnUrl", vnpayConfig.getReturnUrl());
        params.put("vnp_IpAddr", "127.0.0.1"); // nếu muốn lấy ip thật thì truyền từ controller
        params.put("vnp_CreateDate", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));

        // hết hạn thanh toán (tuỳ chọn)
        params.put("vnp_ExpireDate", LocalDateTime.now().plusMinutes(15)
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));


        // 5) Create secure hash + payUrl
        String queryString = buildQueryString(params);
        String hashData = buildHashData(params);
        String secureHash = hmacSHA512(vnpayConfig.getHashSecret(), hashData);

        String payUrl = vnpayConfig.getPayUrl()
                + "?"
                + buildQueryString(params)
                + "&vnp_SecureHash=" + secureHash;

        log.info("hashData={}", hashData);
        log.info("secureHash={}", secureHash);
        log.info("payUrl={}", payUrl);

        // 6) Update transaction status (optional)
        tx.setStatus("REDIRECTED");
        tx.setUpdatedAt(LocalDateTime.now());
        transactionRepository.save(tx);

        return CreateVnpayPaymentResponse.builder()
                .paymentId(payment.getPaymentId())
                .transactionId(tx.getTransactionId())
                .vnpTxnRef(vnpTxnRef)
                .payUrl(payUrl)
                .status(payment.getPaymentStatus())
                .build();
    }

    @Override
    @Transactional
    public VnpayReturnResponse processReturn(Map<String, String> params) {
        // 1) Lấy secure hash VNPay gửi về
        String vnpSecureHash = params.get("vnp_SecureHash");
        if (vnpSecureHash == null || vnpSecureHash.isBlank()) {
            return VnpayReturnResponse.builder()
                    .validSignature(false)
                    .transactionStatus("UNKNOWN")
                    .message("Missing vnp_SecureHash")
                    .build();
        }

        // 2) Tạo bản copy để verify (bỏ hash fields)
        Map<String, String> verifyParams = new HashMap<>(params);
        verifyParams.remove("vnp_SecureHash");
        verifyParams.remove("vnp_SecureHashType");

        String hashData = buildHashData(verifyParams);
        String myHash = VnpayUtils.hmacSHA512(vnpayConfig.getHashSecret().trim(), hashData);

        boolean valid = myHash.equalsIgnoreCase(vnpSecureHash);

        // 3) Tìm transaction theo vnp_TxnRef
        String vnpTxnRef = params.get("vnp_TxnRef");
        Transaction tx = transactionRepository.findByVnpTxnRef(vnpTxnRef)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found for vnp_TxnRef=" + vnpTxnRef));

        // 4) Update Transaction (luôn lưu raw params để audit)
        tx.setRawReturnParams(toRawString(params));
        tx.setReturnReceivedAt(LocalDateTime.now());
        tx.setSecureHashValid(valid);

        // 5) Nếu chữ ký sai -> đánh UNKNOWN và KHÔNG cập nhật payment success
        if (!valid) {
            tx.setStatus("UNKNOWN");
            tx.setUpdatedAt(LocalDateTime.now());
            transactionRepository.save(tx);

            return VnpayReturnResponse.builder()
                    .validSignature(false)
                    .paymentId(tx.getPayment().getPaymentId())
                    .transactionId(tx.getTransactionId())
                    .orderId(tx.getPayment().getOrderId())
                    .vnpTxnRef(vnpTxnRef)
                    .vnpResponseCode(params.get("vnp_ResponseCode"))
                    .vnpTransactionStatus(params.get("vnp_TransactionStatus"))
                    .paymentStatus(tx.getPayment().getPaymentStatus())
                    .transactionStatus("UNKNOWN")
                    .message("Invalid signature")
                    .build();
        }

        // 6) Chữ ký OK -> map code -> transaction status
        String responseCode = params.get("vnp_ResponseCode");        // "00" success
        String txnStatus = params.get("vnp_TransactionStatus");      // thường "00" success

        tx.setVnpResponseCode(responseCode);
        tx.setVnpTransactionStatus(txnStatus);
        tx.setVnpTransactionNo(params.get("vnp_TransactionNo"));
        tx.setBankCode(params.get("vnp_BankCode"));
        tx.setCardType(params.get("vnp_CardType"));

        String mappedTxStatus = mapReturnStatus(responseCode);
        tx.setStatus(mappedTxStatus);
        tx.setUpdatedAt(LocalDateTime.now());
        transactionRepository.save(tx);

        // 7) Policy: ReturnUrl cập nhật Payment hay không?
        // Khuyến nghị: Payment chỉ CHỐT ở IPN. Nhưng bạn có thể set tạm cho UX:
        Payment payment = tx.getPayment();

        // Nếu user hủy thì có thể set luôn CANCELLED (an toàn)
        if ("CANCELLED".equals(mappedTxStatus)) {
            payment.setPaymentStatus("CANCELLED");
            payment.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(payment);
        }
        // Nếu SUCCESS ở return => vẫn để PENDING chờ IPN (an toàn)
        // Nếu bạn muốn set luôn SUCCESS ở return thì mở comment dưới (không khuyến nghị):
        // if ("SUCCESS".equals(mappedTxStatus)) { payment.setPaymentStatus("SUCCESS"); ... }

        return VnpayReturnResponse.builder()
                .validSignature(true)
                .paymentId(payment.getPaymentId())
                .transactionId(tx.getTransactionId())
                .orderId(payment.getOrderId())
                .vnpTxnRef(vnpTxnRef)
                .vnpResponseCode(responseCode)
                .vnpTransactionStatus(txnStatus)
                .paymentStatus(payment.getPaymentStatus())
                .transactionStatus(mappedTxStatus)
                .message(buildMessage(mappedTxStatus))
                .build();
    }

    private String mapReturnStatus(String vnpResponseCode) {
        if ("00".equals(vnpResponseCode)) return "SUCCESS";
        if ("24".equals(vnpResponseCode)) return "CANCELLED";
        return "FAILED";
    }

    private String buildMessage(String txStatus) {
        return switch (txStatus) {
            case "SUCCESS" -> "Thanh toán thành công (đang xác nhận).";
            case "CANCELLED" -> "Bạn đã hủy giao dịch.";
            case "FAILED" -> "Thanh toán thất bại.";
            default -> "Trạng thái không xác định.";
        };
    }

    private String buildOrderInfo(String orderId) {
        return "Thanh toan don hang " + orderId;
    }

    private String generateTxnRef(String paymentId) {
        // mã đủ unique; VNPay thường nhận <= 50 ký tự
        return paymentId.replace("-", "") + "_" + System.currentTimeMillis();
    }

    private String buildQueryString(Map<String, String> params) {
        List<String> keys = new ArrayList<>(params.keySet());
        Collections.sort(keys);

        StringBuilder sb = new StringBuilder();
        for (String key : keys) {
            String value = params.get(key);
            if (value != null && !value.isBlank()) {
                sb.append(URLEncoder.encode(key, StandardCharsets.UTF_8));
                sb.append("=");
                sb.append(URLEncoder.encode(value, StandardCharsets.UTF_8));
                sb.append("&");
            }
        }
        sb.deleteCharAt(sb.length() - 1);
        return sb.toString();
    }

    // Hash data format: key=value&key=value... (sorted, NOT include vnp_SecureHash)
    private String buildHashData(Map<String, String> params) {
        List<String> keys = new ArrayList<>(params.keySet());
        Collections.sort(keys);

        StringBuilder sb = new StringBuilder();
        for (String key : keys) {
            String value = params.get(key);
            if (value != null && !value.isBlank()) {
                sb.append(URLEncoder.encode(key, StandardCharsets.UTF_8));
                sb.append("=");
                sb.append(URLEncoder.encode(value, StandardCharsets.UTF_8));
                sb.append("&");
            }
        }
        sb.deleteCharAt(sb.length() - 1);
        return sb.toString();
    }

    // lưu raw để debug/audit (đơn giản: dạng k=v&k=v)
    private String toRawString(Map<String, String> params) {
        List<String> keys = new ArrayList<>(params.keySet());
        Collections.sort(keys);

        StringBuilder sb = new StringBuilder();
        for (String k : keys) {
            String v = params.get(k);
            if (v != null) sb.append(k).append("=").append(v).append("&");
        }
        if (!sb.isEmpty()) sb.deleteCharAt(sb.length() - 1);
        return sb.toString();
    }

}
