package com.ducmanh.payment_service.repository;

import com.ducmanh.payment_service.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {
    Optional<Transaction> findByVnpTxnRef(String vnpTxnRef);
}
