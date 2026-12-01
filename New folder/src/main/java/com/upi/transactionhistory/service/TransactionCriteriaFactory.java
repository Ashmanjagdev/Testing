package com.upi.transactionhistory.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.upi.transactionhistory.domain.StatementPeriod;
import com.upi.transactionhistory.dto.TransactionCriteria;
import com.upi.transactionhistory.dto.TransactionSearchRequest;
import com.upi.transactionhistory.exception.InvalidFilterException;

@Component
public class TransactionCriteriaFactory {

    static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999999.99");

    private final Clock clock;

    @Autowired
    public TransactionCriteriaFactory() {
        this(Clock.systemUTC());
    }

    TransactionCriteriaFactory(Clock clock) {
        this.clock = clock;
    }

    public TransactionCriteria create(String accountId, TransactionSearchRequest request) {
        StatementPeriod period = request.period();
        YearMonth currentMonth = YearMonth.now(clock);
        LocalDate periodStart = period.startDate(currentMonth);
        LocalDate periodEnd = period.endDate(currentMonth);

        LocalDate fromDate = request.fromDate() == null ? periodStart : request.fromDate();
        LocalDate toDate = request.toDate() == null ? periodEnd : request.toDate();
        if (fromDate.isBefore(periodStart) || toDate.isAfter(periodEnd)) {
            throw new InvalidFilterException("Dates must be between " + periodStart + " and " + periodEnd);
        }
        if (fromDate.isAfter(toDate)) {
            throw new InvalidFilterException("fromDate must not be after toDate");
        }

        BigDecimal minAmount = request.minAmount() == null ? BigDecimal.ZERO : request.minAmount();
        BigDecimal maxAmount = request.maxAmount() == null ? MAX_AMOUNT : request.maxAmount();
        if (minAmount.compareTo(maxAmount) > 0) {
            throw new InvalidFilterException("minAmount must not be greater than maxAmount");
        }

        return new TransactionCriteria(
                accountId,
                fromDate.atStartOfDay(clock.getZone()).toInstant(),
                toDate.plusDays(1).atStartOfDay(clock.getZone()).toInstant(),
                minAmount,
                maxAmount);
    }
}
