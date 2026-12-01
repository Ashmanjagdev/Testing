package com.upi.transactionhistory.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import com.upi.transactionhistory.domain.StatementPeriod;
import com.upi.transactionhistory.dto.TransactionCriteria;
import com.upi.transactionhistory.dto.TransactionSearchRequest;
import com.upi.transactionhistory.exception.InvalidFilterException;

class TransactionCriteriaFactoryTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-11-29T13:04:00Z"), ZoneOffset.UTC);
    private final TransactionCriteriaFactory factory = new TransactionCriteriaFactory(clock);

    @Test
    void lastMonthCoversWholePreviousCalendarMonth() {
        TransactionCriteria criteria = factory.create("ACC1", TransactionSearchRequest.of(StatementPeriod.LAST_MONTH));

        assertThat(criteria.accountId()).isEqualTo("ACC1");
        assertThat(criteria.from()).isEqualTo(Instant.parse("2026-10-01T00:00:00Z"));
        assertThat(criteria.to()).isEqualTo(Instant.parse("2026-11-01T00:00:00Z"));
        assertThat(criteria.minAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(criteria.maxAmount()).isEqualByComparingTo(TransactionCriteriaFactory.MAX_AMOUNT);
    }

    @Test
    void monthBeforeLastCoversSeptember() {
        TransactionCriteria criteria = factory.create("ACC1", TransactionSearchRequest.of(StatementPeriod.MONTH_BEFORE_LAST));

        assertThat(criteria.from()).isEqualTo(Instant.parse("2026-09-01T00:00:00Z"));
        assertThat(criteria.to()).isEqualTo(Instant.parse("2026-10-01T00:00:00Z"));
    }

    @Test
    void defaultPeriodCoversLastTwoMonths() {
        TransactionCriteria criteria = factory.create("ACC1", new TransactionSearchRequest(null, null, null, null, null));

        assertThat(criteria.from()).isEqualTo(Instant.parse("2026-09-01T00:00:00Z"));
        assertThat(criteria.to()).isEqualTo(Instant.parse("2026-11-01T00:00:00Z"));
    }

    @Test
    void appliesDateAndAmountFilters() {
        TransactionSearchRequest request = new TransactionSearchRequest(StatementPeriod.LAST_TWO_MONTHS,
                LocalDate.of(2026, 9, 15), LocalDate.of(2026, 10, 5), new BigDecimal("100"), new BigDecimal("5000"));

        TransactionCriteria criteria = factory.create("ACC1", request);

        assertThat(criteria.from()).isEqualTo(Instant.parse("2026-09-15T00:00:00Z"));
        assertThat(criteria.to()).isEqualTo(Instant.parse("2026-10-06T00:00:00Z"));
        assertThat(criteria.minAmount()).isEqualByComparingTo("100");
        assertThat(criteria.maxAmount()).isEqualByComparingTo("5000");
    }

    @Test
    void rejectsDatesOutsidePeriod() {
        TransactionSearchRequest request = new TransactionSearchRequest(StatementPeriod.LAST_MONTH,
                LocalDate.of(2026, 9, 30), null, null, null);

        assertThatThrownBy(() -> factory.create("ACC1", request))
                .isInstanceOf(InvalidFilterException.class)
                .hasMessageContaining("2026-10-01");
    }

    @Test
    void rejectsFromDateAfterToDate() {
        TransactionSearchRequest request = new TransactionSearchRequest(StatementPeriod.LAST_MONTH,
                LocalDate.of(2026, 10, 20), LocalDate.of(2026, 10, 10), null, null);

        assertThatThrownBy(() -> factory.create("ACC1", request)).isInstanceOf(InvalidFilterException.class);
    }

    @Test
    void rejectsMinAmountGreaterThanMaxAmount() {
        TransactionSearchRequest request = new TransactionSearchRequest(StatementPeriod.LAST_MONTH,
                null, null, new BigDecimal("500"), new BigDecimal("100"));

        assertThatThrownBy(() -> factory.create("ACC1", request)).isInstanceOf(InvalidFilterException.class);
    }
}
