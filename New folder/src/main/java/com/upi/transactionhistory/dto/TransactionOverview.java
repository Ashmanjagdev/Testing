package com.upi.transactionhistory.dto;

public record TransactionOverview(TransactionPage lastMonth, TransactionPage monthBeforeLast) {
}
