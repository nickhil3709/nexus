package com.nexus.transaction;

public record TransactionResponse(Long transactionId, TransactionStatus status, String message) {
}