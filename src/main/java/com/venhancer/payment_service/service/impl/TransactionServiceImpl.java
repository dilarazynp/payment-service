package com.venhancer.payment_service.service.impl;

import com.venhancer.payment_service.entity.Transaction;
import com.venhancer.payment_service.exception.PaymentRequestException;
import com.venhancer.payment_service.repository.TransactionRepository;
import com.venhancer.payment_service.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;

    @Transactional
    @Override
    public Transaction saveFromCallback(Map<String, String> payload) {

        String orderNo = payload.get("order_no");
        String invoiceId = payload.get("invoice_id");

        if (invoiceId == null || invoiceId.isBlank()) {
            throw new PaymentRequestException("Missing invoice_id in callback payload");
        }

        Optional<Transaction> existingOpt = transactionRepository.findByOrderNo(orderNo);
        if (existingOpt.isEmpty()) {
            existingOpt = transactionRepository.findByInvoiceId(invoiceId);
        }

        Transaction txn = existingOpt.orElseThrow(() ->
                new PaymentRequestException("Transaction not found for order_no or invoice_id: "
                        + orderNo + " / " + invoiceId));

        txn.setStatus(payload.getOrDefault("status_description", "COMPLETED"));
        txn.setErrorCode(payload.getOrDefault("error_code", ""));
        txn.setErrorMessage(payload.getOrDefault("error", ""));
        txn.setAuthCode(payload.get("auth_code"));
        txn.setCardNumberMasked(payload.get("credit_card_no"));
        txn.setAmount(parseAmount(payload.get("amount")));

        Transaction saved = transactionRepository.save(txn);
        log.info("Transaction updated successfully → ID: {}, Status: {}", saved.getId(), saved.getStatus());
        return saved;
    }

    private BigDecimal parseAmount(String amountStr) {
        try {
            if (amountStr == null || amountStr.isBlank()) return BigDecimal.ZERO;
            return new BigDecimal(amountStr);
        } catch (NumberFormatException e) {
            log.warn("Invalid amount format '{}', defaulting to 0", amountStr);
            return BigDecimal.ZERO;
        }
    }
}
