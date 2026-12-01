package com.upi.transactionhistory.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.upi.transactionhistory.TestData;
import com.upi.transactionhistory.domain.StatementPeriod;
import com.upi.transactionhistory.dto.TransactionOverview;
import com.upi.transactionhistory.dto.TransactionPage;
import com.upi.transactionhistory.dto.TransactionSearchRequest;

class TransactionOverviewServiceTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-11-29T13:04:00Z"), ZoneOffset.UTC);
    private final TransactionCriteriaFactory criteriaFactory = new TransactionCriteriaFactory(clock);
    private final TransactionQueryService queryService = mock(TransactionQueryService.class);
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final TransactionOverviewService service = new TransactionOverviewService(queryService, criteriaFactory, executor);

    @AfterEach
    void tearDown() {
        executor.shutdownNow();
    }

    @Test
    void fetchesBothMonthsInParallel() {
        CountDownLatch bothStarted = new CountDownLatch(2);
        Set<String> threads = ConcurrentHashMap.newKeySet();
        stubPeriod(StatementPeriod.LAST_MONTH, TestData.page("OCT"), bothStarted, threads);
        stubPeriod(StatementPeriod.MONTH_BEFORE_LAST, TestData.page("SEP"), bothStarted, threads);

        TransactionOverview overview = service.overview("ACC1", 20);

        assertThat(overview.lastMonth().transactions().get(0).transactionRef()).isEqualTo("OCT");
        assertThat(overview.monthBeforeLast().transactions().get(0).transactionRef()).isEqualTo("SEP");
        assertThat(threads).hasSize(2).doesNotContain(Thread.currentThread().getName());
    }

    private void stubPeriod(StatementPeriod period, TransactionPage page, CountDownLatch bothStarted, Set<String> threads) {
        when(queryService.search(eq(criteriaFactory.create("ACC1", TransactionSearchRequest.of(period))), eq(0), eq(20)))
                .thenAnswer(invocation -> {
                    threads.add(Thread.currentThread().getName());
                    bothStarted.countDown();
                    assertThat(bothStarted.await(5, TimeUnit.SECONDS)).isTrue();
                    return page;
                });
    }
}
