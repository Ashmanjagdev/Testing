package com.upi.transactionhistory.service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.upi.transactionhistory.dto.TransactionCriteria;
import com.upi.transactionhistory.dto.TransactionResponse;
import com.upi.transactionhistory.repository.TransactionRepository;

@Service
public class TransactionExportService {

    static final String HEADER = "transaction_ref,payer_vpa,payee_vpa,amount,type,status,remarks,created_at\n";

    private static final int BUFFER_SIZE = 64 * 1024;

    private final TransactionRepository repository;

    public TransactionExportService(TransactionRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public void export(TransactionCriteria criteria, OutputStream outputStream) throws IOException {
        Writer writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8), BUFFER_SIZE);
        writer.write(HEADER);
        try (Stream<TransactionResponse> rows = repository.streamAll(
                criteria.accountId(),
                criteria.from(),
                criteria.to(),
                criteria.minAmount(),
                criteria.maxAmount())) {
            Iterator<TransactionResponse> iterator = rows.iterator();
            while (iterator.hasNext()) {
                writer.write(toCsvLine(iterator.next()));
            }
        }
        writer.flush();
    }

    private static String toCsvLine(TransactionResponse row) {
        return String.join(",",
                escape(row.transactionRef()),
                escape(row.payerVpa()),
                escape(row.payeeVpa()),
                row.amount().toPlainString(),
                row.type().name(),
                row.status().name(),
                escape(row.remarks()),
                row.createdAt().toString()) + "\n";
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
