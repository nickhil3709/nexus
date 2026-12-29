package com.nexus.transaction;

public enum TransactionStatus {
    RECEIVED,
    PROCESSING,
    COMPLETED,
    FAILED;

    public boolean canMoveTo(TransactionStatus next){
        return switch (this){
            case RECEIVED -> next == PROCESSING;
            case PROCESSING -> next == COMPLETED || next == FAILED;
            case FAILED -> next == PROCESSING;
            case COMPLETED -> false;
        };
    }
}