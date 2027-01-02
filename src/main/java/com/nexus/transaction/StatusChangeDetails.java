package com.nexus.transaction;

import java.time.Instant;

public record StatusChangeDetails(TransactionStatus status, Instant changedAt) {
    public static StatusChangeDetails from(StatusChange c) {
        return new StatusChangeDetails(c.getStatus(),c.getChangedAt());
    }
}
