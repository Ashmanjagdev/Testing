package com.upi.transactionhistory.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionCriteria(String accountId, Instant from, Instant to, BigDecimal minAmount, BigDecimal maxAmount) {
}
