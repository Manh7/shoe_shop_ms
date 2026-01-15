package com.ducmanh.payment_service.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "payment")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "payment_id")
    String paymentId;

    @Column(name = "order_id", nullable = false)
    String orderId;

    @Column(name = "payment_method", nullable = false, length = 30)
    String paymentMethod; // VNPAY / COD / ...

    @Column(name = "payment_status", nullable = false, length = 30)
    String paymentStatus; // PENDING / SUCCESS / FAILED / CANCELLED / EXPIRED

    @Column(name = "order_code")
    Integer orderCode; // nếu bạn cần map theo yêu cầu hệ thống

    @Column(name = "amount", nullable = false)
    Integer amount; // số tiền (VND)

    @Column(name = "currency", nullable = false, length = 10)
    String currency; // "VND"

    @Column(name = "created_at")
    LocalDateTime createdAt;

    @Column(name = "updated_at")
    LocalDateTime updatedAt;

    @OneToMany(mappedBy = "payment", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @Builder.Default
    List<Transaction> transactions = new ArrayList<>();

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
