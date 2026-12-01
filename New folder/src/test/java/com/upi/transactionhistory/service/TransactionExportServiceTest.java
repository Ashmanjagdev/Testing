package com.upi.transactionhistory.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.upi.transactionhistory.TestData;
import com.upi.transactionhistory.dto.TransactionCriteria;
import com.upi.transactionhistory.dto.TransactionResponse;
import com.upi.transactionhistory.repository.TransactionRepository;

class TransactionExportServiceTest {

    private final TransactionRepository repository = mock(TransactionRepository.class);
    private final TransactionExportService service = new TransactionExportService(repository);
    private final TransactionCriteria criteria = TestData.criteria();

    @Test
    void writesHeaderAndEscapedRows() throws Exception {
        stubRows(Stream.of(TestData.response("T1", "Lunch"), TestData.response("T2", "Rent, \"Nov\""),
                TestData.response("T3", null)));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        service.export(criteria, out);

        assertThat(out.toString(StandardCharsets.UTF_8)).isEqualTo(TransactionExportService.HEADER
                + "T1,alice@upi,bob@upi,250.50,DEBIT,SUCCESS,Lunch,2026-10-10T05:30:00Z\n"
                + "T2,alice@upi,bob@upi,250.50,DEBIT,SUCCESS,\"Rent, \"\"Nov\"\"\",2026-10-10T05:30:00Z\n"
                + "T3,alice@upi,bob@upi,250.50,DEBIT,SUCCESS,,2026-10-10T05:30:00Z\n");
    }

    @Test
    void writesOnlyHeaderWhenNoRows() throws Exception {
        stubRows(Stream.empty());
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        service.export(criteria, out);

        assertThat(out.toString(StandardCharsets.UTF_8)).isEqualTo(TransactionExportService.HEADER);
    }

    @Test
    void streamsLargeResultAndClosesCursor() throws Exception {
        AtomicBoolean closed = new AtomicBoolean();
        int rows = 200_000;
        stubRows(Stream.iterate(0, i -> i + 1).limit(rows)
                .map(i -> TestData.response("T" + i, "Bulk"))
                .onClose(() -> closed.set(true)));
        CountingOutputStream out = new CountingOutputStream();

        service.export(criteria, out);

        assertThat(out.lines).isEqualTo(rows + 1);
        assertThat(closed).isTrue();
    }

    private void stubRows(Stream<TransactionResponse> rows) {
        when(repository.streamAll(criteria.accountId(), criteria.from(), criteria.to(),
                criteria.minAmount(), criteria.maxAmount())).thenReturn(rows);
    }

    private static class CountingOutputStream extends java.io.OutputStream {

        private long lines;

        @Override
        public void write(int b) {
            if (b == '\n') {
                lines++;
            }
        }
    }
}
