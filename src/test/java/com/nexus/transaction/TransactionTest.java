package com.nexus.transaction;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransactionTest {

    @Test
    void fourthBankFailureStopsRetrying() {
        var transaction = new Transaction(null, "TEST-1", "1234567890", "0000000000",
                new BigDecimal("2500.00"), "INR", "NEFT");

        for (int attempt = 1; attempt <= 4; attempt++) {
            transaction.changeStatus(TransactionStatus.PROCESSING);
            transaction.recordBankFailure();
            if (attempt < 4) {
                transaction.retryNow();
            }
        }

        assertEquals(TransactionStatus.DEAD_LETTERED, transaction.getStatus());
    }


}
