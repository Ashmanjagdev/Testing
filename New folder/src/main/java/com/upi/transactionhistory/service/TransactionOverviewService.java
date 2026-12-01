package com.upi.transactionhistory.service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.upi.transactionhistory.domain.StatementPeriod;
import com.upi.transactionhistory.dto.TransactionOverview;
import com.upi.transactionhistory.dto.TransactionPage;
import com.upi.transactionhistory.dto.TransactionSearchRequest;

@Service
public class TransactionOverviewService {

    private final TransactionQueryService queryService;
    private final TransactionCriteriaFactory criteriaFactory;
    private final Executor queryExecutor;

    public TransactionOverviewService(TransactionQueryService queryService,
                                      TransactionCriteriaFactory criteriaFactory,
                                      @Qualifier("queryExecutor") Executor queryExecutor) {
        this.queryService = queryService;
        this.criteriaFactory = criteriaFactory;
        this.queryExecutor = queryExecutor;
    }

    public TransactionOverview overview(String accountId, int size) {
        CompletableFuture<TransactionPage> lastMonth = firstPageAsync(accountId, StatementPeriod.LAST_MONTH, size);
        CompletableFuture<TransactionPage> monthBeforeLast = firstPageAsync(accountId, StatementPeriod.MONTH_BEFORE_LAST, size);
        return lastMonth.thenCombine(monthBeforeLast, TransactionOverview::new).join();
    }

    private CompletableFuture<TransactionPage> firstPageAsync(String accountId, StatementPeriod period, int size) {
        return CompletableFuture.supplyAsync(
                () -> queryService.search(criteriaFactory.create(accountId, TransactionSearchRequest.of(period)), 0, size),
                queryExecutor);
    }
}
