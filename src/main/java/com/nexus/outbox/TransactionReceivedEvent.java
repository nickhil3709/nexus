package com.nexus.outbox;

public record TransactionReceivedEvent(Long transactionId, String referenceId) {
}
