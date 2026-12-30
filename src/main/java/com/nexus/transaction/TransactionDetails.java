package com.nexus.transaction;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionDetails(
        Long id, String referenceId, String sourceAccount, String destinationAccount,
        BigDecimal amount, String currency, String transactionType,
        TransactionStatus status, Instant createdAt) {

    public static TransactionDetails from(Transaction t) {
        return new TransactionDetails(t.getId(), t.getReferenceId(), t.getSourceAccount(),
                t.getDestinationAccount(), t.getAmount(), t.getCurrency(),
                t.getTransactionType(), t.getStatus(), t.getCreatedAt());
    }
}