package com.nexus.transaction;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionStatusTest {

@Test
void receivedCanMoveToProcessing() {
    assertTrue(TransactionStatus.RECEIVED.canMoveTo(TransactionStatus.PROCESSING));
}

@Test
void completedCannotMoveToProcessing(){
    assertFalse(TransactionStatus.COMPLETED.canMoveTo(TransactionStatus.PROCESSING));
}

@Test
void receivedCannotSkipToCompleted() {
    assertFalse(TransactionStatus.RECEIVED.canMoveTo(TransactionStatus.COMPLETED));
}
}
