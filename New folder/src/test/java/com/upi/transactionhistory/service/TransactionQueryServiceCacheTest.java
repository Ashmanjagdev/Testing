package com.upi.transactionhistory.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import com.upi.transactionhistory.TestData;
import com.upi.transactionhistory.dto.TransactionCriteria;
import com.upi.transactionhistory.dto.TransactionPage;
import com.upi.transactionhistory.repository.TransactionRepository;

@SpringJUnitConfig
class TransactionQueryServiceCacheTest {

    @Configuration
    @EnableCaching
    @Import(TransactionQueryService.class)
    static class Config {

        @Bean
        CacheManager cacheManager() {
            return new ConcurrentMapCacheManager(TransactionQueryService.CACHE_NAME);
        }
    }

    @MockBean
    private TransactionRepository repository;

    @Autowired
    private TransactionQueryService service;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void setUp() {
        cacheManager.getCache(TransactionQueryService.CACHE_NAME).clear();
        when(repository.search(any(), any(), any(), any(), any(), any()))
                .thenReturn(new SliceImpl<>(List.of(TestData.response("T1", "Lunch")), PageRequest.of(0, 20), false));
    }

    @Test
    void repeatedSearchIsServedFromCache() {
        TransactionCriteria criteria = TestData.criteria();

        TransactionPage first = service.search(criteria, 0, 20);
        TransactionPage second = service.search(criteria, 0, 20);

        assertThat(second).isEqualTo(first);
        verify(repository, times(1)).search(any(), any(), any(), any(), any(), any());
    }

    @Test
    void differentPageHitsDatabase() {
        TransactionCriteria criteria = TestData.criteria();

        service.search(criteria, 0, 20);
        service.search(criteria, 1, 20);

        verify(repository, times(2)).search(any(), any(), any(), any(), any(), any());
    }

    @Test
    void concurrentSearchesForSameKeyHitDatabaseOnce() throws Exception {
        TransactionCriteria criteria = TestData.criteria();
        ExecutorService executor = Executors.newFixedThreadPool(8);
        List<Callable<TransactionPage>> calls = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            calls.add(() -> service.search(criteria, 0, 20));
        }

        List<Future<TransactionPage>> results = executor.invokeAll(calls);
        executor.shutdown();

        for (Future<TransactionPage> result : results) {
            assertThat(result.get().transactions()).hasSize(1);
        }
        verify(repository, times(1)).search(any(), any(), any(), any(), any(), any());
    }
}
