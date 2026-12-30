package com.nexus.transaction;

import com.nexus.bank.BankClient;
import com.nexus.bank.BankResult;
import com.nexus.worker.TransactionProcessor;
import com.nexus.worker.TransactionWorker;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class TransactionWorkerTest {

    @Test
    void duplicateMessageCallsTheBankOnce() {
        var transaction = new Transaction(null, "TEST-1", "1234567890", "9876543210",
                new BigDecimal("2500.00"), "INR", "NEFT");
        var repository = mock(TransactionRepository.class);
        var bankClient = mock(BankClient.class);
        when(repository.findById(1L)).thenReturn(Optional.of(transaction));
        when(bankClient.transfer(transaction)).thenReturn(BankResult.APPROVED);


        var worker = new TransactionWorker(new ObjectMapper(),
                new TransactionProcessor(repository), bankClient);
        String message = "{\"transactionId\":1,\"referenceId\":\"TEST-1\"}";

        worker.onMessage(message);
        worker.onMessage(message);
        verify(bankClient, times(1)).transfer(transaction);
        assertEquals(TransactionStatus.COMPLETED,transaction.getStatus());
    }
}
