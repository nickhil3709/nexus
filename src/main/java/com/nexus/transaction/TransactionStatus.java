package com.nexus.transaction;

public enum TransactionStatus {
    RECEIVED,
    PROCESSING,
    COMPLETED,
    FAILED,
    RETRY_SCHEDULED,
    DEAD_LETTERED;

    public boolean canMoveTo(TransactionStatus next){
        return switch (this){
            case RECEIVED -> next == PROCESSING;
            case PROCESSING -> next == COMPLETED || next == FAILED ||
                               next == RETRY_SCHEDULED || next == DEAD_LETTERED;
            case FAILED -> false;
            case COMPLETED -> false;
            case RETRY_SCHEDULED -> next == RECEIVED;
            case DEAD_LETTERED -> next==RECEIVED;
        };
    }
}