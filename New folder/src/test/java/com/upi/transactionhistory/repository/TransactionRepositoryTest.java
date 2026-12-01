package com.upi.transactionhistory.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;

import com.upi.transactionhistory.domain.Transaction;
import com.upi.transactionhistory.domain.TransactionStatus;
import com.upi.transactionhistory.domain.TransactionType;
import com.upi.transactionhistory.dto.TransactionResponse;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class TransactionRepositoryTest {

    private static final Instant FROM = Instant.parse("2026-09-30T18:30:00Z");
    private static final Instant TO = Instant.parse("2026-10-31T18:30:00Z");
    private static final BigDecimal MAX = new BigDecimal("9999999999999.99");

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private TransactionRepository repository;

    @BeforeEach
    void setUp() {
        persist("T1", "ACC1", "100.00", "2026-10-01T02:00:00Z");
        persist("T2", "ACC1", "2500.00", "2026-10-15T10:00:00Z");
        persist("T3", "ACC1", "750.00", "2026-10-31T18:00:00Z");
        persist("T4", "ACC1", "300.00", "2026-10-31T18:30:00Z");
        persist("T5", "ACC1", "400.00", "2026-09-30T18:29:59Z");
        persist("T6", "ACC2", "500.00", "2026-10-10T10:00:00Z");
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void searchReturnsAccountTransactionsInRangeNewestFirst() {
        Slice<TransactionResponse> slice = repository.search("ACC1", FROM, TO, BigDecimal.ZERO, MAX, PageRequest.of(0, 10));

        assertThat(refs(slice.getContent())).containsExactly("T3", "T2", "T1");
        assertThat(slice.hasNext()).isFalse();
    }

    @Test
    void searchFiltersByAmount() {
        Slice<TransactionResponse> slice = repository.search("ACC1", FROM, TO,
                new BigDecimal("500"), new BigDecimal("3000"), PageRequest.of(0, 10));

        assertThat(refs(slice.getContent())).containsExactly("T3", "T2");
    }

    @Test
    void searchPaginatesWithoutCountQuery() {
        Slice<TransactionResponse> first = repository.search("ACC1", FROM, TO, BigDecimal.ZERO, MAX, PageRequest.of(0, 2));
        Slice<TransactionResponse> second = repository.search("ACC1", FROM, TO, BigDecimal.ZERO, MAX, PageRequest.of(1, 2));

        assertThat(refs(first.getContent())).containsExactly("T3", "T2");
        assertThat(first.hasNext()).isTrue();
        assertThat(refs(second.getContent())).containsExactly("T1");
        assertThat(second.hasNext()).isFalse();
    }

    @Test
    void streamAllReturnsEveryMatchingRow() {
        try (Stream<TransactionResponse> rows = repository.streamAll("ACC1", FROM, TO, BigDecimal.ZERO, MAX)) {
            assertThat(rows.map(TransactionResponse::transactionRef)).containsExactly("T3", "T2", "T1");
        }
    }

    private void persist(String ref, String accountId, String amount, String createdAt) {
        entityManager.persist(new Transaction(ref, accountId, "alice@upi", "bob@upi", new BigDecimal(amount),
                TransactionType.DEBIT, TransactionStatus.SUCCESS, "Test", Instant.parse(createdAt)));
    }

    private static List<String> refs(List<TransactionResponse> rows) {
        return rows.stream().map(TransactionResponse::transactionRef).toList();
    }
}
