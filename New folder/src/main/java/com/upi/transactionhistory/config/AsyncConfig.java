package com.upi.transactionhistory.config;

import java.time.Duration;
import java.util.concurrent.ThreadPoolExecutor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AsyncConfig implements WebMvcConfigurer {

    @Value("${transactions.query.threads}")
    private int queryThreads;

    @Value("${transactions.export.threads}")
    private int exportThreads;

    @Value("${transactions.export.queue-capacity}")
    private int exportQueueCapacity;

    @Value("${transactions.export.timeout}")
    private Duration exportTimeout;

    @Bean
    public ThreadPoolTaskExecutor queryExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix("txn-query-");
        executor.setCorePoolSize(queryThreads);
        executor.setMaxPoolSize(queryThreads);
        executor.setQueueCapacity(queryThreads * 10);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    @Bean
    public ThreadPoolTaskExecutor exportExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setThreadNamePrefix("txn-export-");
        executor.setCorePoolSize(exportThreads);
        executor.setMaxPoolSize(exportThreads);
        executor.setQueueCapacity(exportQueueCapacity);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }

    @Override
    public void configureAsyncSupport(AsyncSupportConfigurer configurer) {
        configurer.setTaskExecutor(exportExecutor());
        configurer.setDefaultTimeout(exportTimeout.toMillis());
    }
}
