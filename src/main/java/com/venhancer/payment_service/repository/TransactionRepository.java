package com.venhancer.payment_service.repository;

import com.venhancer.payment_service.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByOrderNo(String orderNo);
    Optional<Transaction> findByOrderId(String orderId);
    Optional<Transaction> findByInvoiceId(String invoiceId);

}
