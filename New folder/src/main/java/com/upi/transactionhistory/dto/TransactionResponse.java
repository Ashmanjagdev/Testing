package com.upi.transactionhistory.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.upi.transactionhistory.domain.TransactionStatus;
import com.upi.transactionhistory.domain.TransactionType;

public record TransactionResponse(
        String transactionRef,
        String payerVpa,
        String payeeVpa,
        BigDecimal amount,
        TransactionType type,
        TransactionStatus status,
        String remarks,
        Instant createdAt) {
}
