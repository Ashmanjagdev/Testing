package com.upi.transactionhistory;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.upi.transactionhistory.domain.TransactionStatus;
import com.upi.transactionhistory.domain.TransactionType;
import com.upi.transactionhistory.dto.TransactionCriteria;
import com.upi.transactionhistory.dto.TransactionPage;
import com.upi.transactionhistory.dto.TransactionResponse;

public final class TestData {

    private TestData() {
    }

    public static TransactionCriteria criteria() {
        return new TransactionCriteria("ACC1", Instant.parse("2026-09-30T18:30:00Z"),
                Instant.parse("2026-10-31T18:30:00Z"), BigDecimal.ZERO, new BigDecimal("100000"));
    }

    public static TransactionResponse response(String ref, String remarks) {
        return new TransactionResponse(ref, "alice@upi", "bob@upi", new BigDecimal("250.50"),
                TransactionType.DEBIT, TransactionStatus.SUCCESS, remarks, Instant.parse("2026-10-10T05:30:00Z"));
    }

    public static TransactionPage page(String ref) {
        return new TransactionPage(List.of(response(ref, "Lunch")), 0, 20, false);
    }
}
