package com.upi.transactionhistory.dto;

import java.util.List;

public record TransactionPage(List<TransactionResponse> transactions, int page, int size, boolean hasNext) {
}
