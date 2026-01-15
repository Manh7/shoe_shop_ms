package com.ducmanh.payment_service.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "transaction")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "transaction_id")
    String transactionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id", nullable = false)
    @JsonIgnoreProperties({"transactions"})
    Payment payment;


    @Column(name = "provider", nullable = false, length = 30)
    String provider; // VNPAY

    @Column(name = "status", nullable = false, length = 30)
    String status; // INIT / SUCCESS / FAILED / CANCELLED / UNKNOWN

    @Column(name = "amount", nullable = false)
    Integer amount;

    // ===== VNPay mapping =====
    @Column(name = "vnp_txn_ref", length = 50)
    String vnpTxnRef; // vnp_TxnRef (mã bạn tạo gửi lên VNPay)

    @Column(name = "vnp_transaction_no", length = 50)
    String vnpTransactionNo; // vnp_TransactionNo (VNPay trả về)

    @Column(name = "vnp_response_code", length = 10)
    String vnpResponseCode; // vnp_ResponseCode

    @Column(name = "vnp_transaction_status", length = 10)
    String vnpTransactionStatus; // (hay có ở IPN/Query)

    @Column(name = "bank_code", length = 30)
    String bankCode; // vnp_BankCode

    @Column(name = "card_type", length = 30)
    String cardType; // vnp_CardType

    @Column(name = "secure_hash_valid")
    Boolean secureHashValid; // kết quả verify hash

    @Column(name = "raw_return_params", columnDefinition = "TEXT")
    String rawReturnParams; // lưu raw params return (json string)

    @Column(name = "raw_ipn_params", columnDefinition = "TEXT")
    String rawIpnParams; // lưu raw params ipn (json string)

    @Column(name = "return_received_at")
    LocalDateTime returnReceivedAt;

    @Column(name = "ipn_received_at")
    LocalDateTime ipnReceivedAt;

    @Column(name = "created_at")
    LocalDateTime createdAt;

    @Column(name = "updated_at")
    LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.secureHashValid == null) this.secureHashValid = Boolean.FALSE;
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
