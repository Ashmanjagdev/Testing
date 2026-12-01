package com.upi.transactionhistory.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.upi.transactionhistory.domain.StatementPeriod;

import jakarta.validation.constraints.DecimalMin;

public record TransactionSearchRequest(
        StatementPeriod period,
        LocalDate fromDate,
        LocalDate toDate,
        @DecimalMin("0.00") BigDecimal minAmount,
        @DecimalMin("0.00") BigDecimal maxAmount) {

    public TransactionSearchRequest {
        period = period == null ? StatementPeriod.LAST_TWO_MONTHS : period;
    }

    public static TransactionSearchRequest of(StatementPeriod period) {
        return new TransactionSearchRequest(period, null, null, null, null);
    }
}
