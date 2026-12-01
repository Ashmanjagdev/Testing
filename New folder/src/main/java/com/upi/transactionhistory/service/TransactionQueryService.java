package com.upi.transactionhistory.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.upi.transactionhistory.dto.TransactionCriteria;
import com.upi.transactionhistory.dto.TransactionPage;
import com.upi.transactionhistory.dto.TransactionResponse;
import com.upi.transactionhistory.repository.TransactionRepository;

@Service
public class TransactionQueryService {

    public static final String CACHE_NAME = "transactions";

    private final TransactionRepository repository;

    public TransactionQueryService(TransactionRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CACHE_NAME, key = "#criteria + ':' + #page + ':' + #size", sync = true)
    public TransactionPage search(TransactionCriteria criteria, int page, int size) {
        Slice<TransactionResponse> slice = repository.search(
                criteria.accountId(),
                criteria.from(),
                criteria.to(),
                criteria.minAmount(),
                criteria.maxAmount(),
                PageRequest.of(page, size));
        return new TransactionPage(slice.getContent(), page, size, slice.hasNext());
    }
}
