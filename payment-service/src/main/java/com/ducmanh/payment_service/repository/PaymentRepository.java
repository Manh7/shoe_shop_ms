package com.ducmanh.payment_service.repository;

import com.ducmanh.payment_service.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, String> {
    Optional<Payment> findByOrderIdAndPaymentMethod(String orderId, String paymentMethod);
}
