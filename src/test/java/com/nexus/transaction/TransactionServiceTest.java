package com.nexus.transaction;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;

import com.nexus.outbox.OutboxEventRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
class TransactionServiceTest {

    @Autowired
    TransactionService service;

    @Autowired
    private EntityManager entityManager;


    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Test
    void sameRequestAtTheSameTimeCreatesOneTransaction() throws Exception {
        String referenceId = "TEST-" + UUID.randomUUID();
        var request = new CreateTransactionRequest(referenceId,
                "1234567890", "9876543210", new BigDecimal("2500.00"), "INR", "NEFT");
        var start = new CountDownLatch(1);
        List<Future<TransactionResponse>> results = new ArrayList<>();

        try (var pool = Executors.newFixedThreadPool(10)) {
            for (int i = 0; i < 10; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    return service.create("MOBILE_BANKING", request);
                }));
            }
            start.countDown();
        }

        Set<Long> ids = new HashSet<>();
        for (Future<TransactionResponse> tr : results) {
            ids.add(tr.get().transactionId());
        }
        assertEquals(1, ids.size());
        assertEquals(1L, outboxEventRepository.countByTransactionReferenceId(referenceId));
    }

    @Test
    void sameReferenceWithDifferentAmountIsRejected() {
        String referenceId = "TEST-" + UUID.randomUUID();
        var first = new CreateTransactionRequest(referenceId,
                "1234567890", "9876543210", new BigDecimal("2500.00"), "INR", "NEFT");

        var second = new CreateTransactionRequest(referenceId, "1234567890", "9876543210", new BigDecimal("9000.00"), "INR", "NEFT");

        service.create("MOBILE_BANKING", first);

        var error = assertThrows(ResponseStatusException.class,
                () -> service.create("MOBILE_BANKING", second));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    @Test
    void unknownIdReturns404() {
        var error = assertThrows(ResponseStatusException.class,
                () -> service.getById(-1L));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }



    @Test
    @Transactional
    void retryIsAddedToTheHistory() {
        var request = new CreateTransactionRequest("TEST-" + UUID.randomUUID(),
                "1234567890", "0000000000", new BigDecimal("2500.00"), "INR", "NEFT");
        Long id = service.create("MOBILE_BANKING", request).transactionId();

        Transaction payment = service.getById(id);

        for (int attempt = 1; attempt <= 4; attempt++) {
            payment.changeStatus(TransactionStatus.PROCESSING);
            payment.recordBankFailure();
            if (attempt < 4) {
                payment.retryNow();
            }
        }

        assertEquals(TransactionStatus.DEAD_LETTERED, payment.getStatus());


        entityManager.flush();
        entityManager.clear();

        service.retry(id);
        entityManager.flush();

        List<StatusChange> history = service.getHistory(id);

        assertEquals(13, history.size());
        assertEquals(TransactionStatus.RECEIVED, history.get(12).getStatus());
    }


    @Test
    @Transactional
    void searchUsesBothFilters() {
        String referenceId = "TEST-" + UUID.randomUUID();
        var request = new CreateTransactionRequest(referenceId,
                "1234567890", "9876543210", new BigDecimal("2500.00"), "INR", "NEFT");
        service.create("MOBILE_BANKING", request);

        String startOfReference = referenceId.substring(0, 20);

        var received = service.getPage(0, 20, TransactionStatus.RECEIVED, startOfReference);
        assertEquals(1, received.getTotalElements());

        var received_1 = service.getPage(0, 20, TransactionStatus.COMPLETED, startOfReference);
        assertEquals(0,received_1.getTotalElements());

        var received_2 = service.getPage(0, 20, null, startOfReference);
        assertEquals(1,received_2.getTotalElements());
    }
}
