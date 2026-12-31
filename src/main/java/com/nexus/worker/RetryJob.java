package com.nexus.worker;

import com.nexus.transaction.Transaction;
import com.nexus.transaction.TransactionRepository;
import com.nexus.transaction.TransactionWriter;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Component
public class RetryJob {

    private final TransactionRepository transactionRepository;
    private final TransactionWriter transactionWriter;
    private static final Logger log = LoggerFactory.getLogger(RetryJob.class);

    public RetryJob(TransactionRepository transactionRepository, TransactionWriter transactionWriter) {
        this.transactionRepository = transactionRepository;
        this.transactionWriter = transactionWriter;
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void retryDue() {

        List<Transaction> retryTransactions = transactionRepository.findDueForRetry();
        for (Transaction t : retryTransactions) {
            t.retryNow();
            transactionWriter.save(t);
        }
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void recoverStuck() {
        List<Transaction> stuckTransactions = transactionRepository.findStuck();
        for (Transaction t : stuckTransactions) {

            log.warn("Transaction {} was stuck in PROCESSING", t.getId());
            t.recordBankFailure();
        }
    }
}