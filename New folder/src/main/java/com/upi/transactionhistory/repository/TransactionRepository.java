package com.upi.transactionhistory.repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.stream.Stream;

import org.hibernate.jpa.HibernateHints;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import com.upi.transactionhistory.domain.Transaction;
import com.upi.transactionhistory.dto.TransactionResponse;

import jakarta.persistence.QueryHint;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    String FILTERED_TRANSACTIONS = """
            select new com.upi.transactionhistory.dto.TransactionResponse(
                t.transactionRef, t.payerVpa, t.payeeVpa, t.amount, t.type, t.status, t.remarks, t.createdAt)
            from Transaction t
            where t.accountId = :accountId
              and t.createdAt >= :from and t.createdAt < :to
              and t.amount between :minAmount and :maxAmount
            order by t.createdAt desc, t.id desc
            """;

    @Query(FILTERED_TRANSACTIONS)
    Slice<TransactionResponse> search(@Param("accountId") String accountId,
                                      @Param("from") Instant from,
                                      @Param("to") Instant to,
                                      @Param("minAmount") BigDecimal minAmount,
                                      @Param("maxAmount") BigDecimal maxAmount,
                                      Pageable pageable);

    @Query(FILTERED_TRANSACTIONS)
    @QueryHints(@QueryHint(name = HibernateHints.HINT_FETCH_SIZE, value = "1000"))
    Stream<TransactionResponse> streamAll(@Param("accountId") String accountId,
                                          @Param("from") Instant from,
                                          @Param("to") Instant to,
                                          @Param("minAmount") BigDecimal minAmount,
                                          @Param("maxAmount") BigDecimal maxAmount);
}
