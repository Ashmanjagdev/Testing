package com.upi.transactionhistory.domain;

import java.time.LocalDate;
import java.time.YearMonth;

public enum StatementPeriod {
    LAST_MONTH(1, 1),
    MONTH_BEFORE_LAST(2, 2),
    LAST_TWO_MONTHS(2, 1);

    private final int startMonthsAgo;
    private final int endMonthsAgo;

    StatementPeriod(int startMonthsAgo, int endMonthsAgo) {
        this.startMonthsAgo = startMonthsAgo;
        this.endMonthsAgo = endMonthsAgo;
    }

    public LocalDate startDate(YearMonth currentMonth) {
        return currentMonth.minusMonths(startMonthsAgo).atDay(1);
    }

    public LocalDate endDate(YearMonth currentMonth) {
        return currentMonth.minusMonths(endMonthsAgo).atEndOfMonth();
    }
}
