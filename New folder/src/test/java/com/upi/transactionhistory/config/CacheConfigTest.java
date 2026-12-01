package com.upi.transactionhistory.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.ByteBuffer;
import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.cache.RedisCacheConfiguration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.upi.transactionhistory.TestData;
import com.upi.transactionhistory.dto.TransactionPage;

class CacheConfigTest {

    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private final RedisCacheConfiguration configuration =
            new CacheConfig().redisCacheConfiguration(objectMapper, Duration.ofMinutes(10));

    @Test
    void usesConfiguredTtl() {
        assertThat(configuration.getTtlFunction().getTimeToLive(null, null)).isEqualTo(Duration.ofMinutes(10));
    }

    @Test
    void serializesTransactionPageRoundTrip() {
        TransactionPage page = TestData.page("T1");

        ByteBuffer bytes = configuration.getValueSerializationPair().write(page);
        Object restored = configuration.getValueSerializationPair().read(bytes);

        assertThat(restored).isEqualTo(page);
    }
}
