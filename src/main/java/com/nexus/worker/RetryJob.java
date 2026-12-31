package com.nexus.worker;

import com.nexus.transaction.Transaction;
import com.nexus.transaction.TransactionRepository;
import com.nexus.transaction.TransactionWriter;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class RetryJob {

    private final TransactionRepository transactionRepository;
    private final TransactionWriter transactionWriter;

    public RetryJob(TransactionRepository transactionRepository, TransactionWriter transactionWriter) {
        this.transactionRepository = transactionRepository;
        this.transactionWriter = transactionWriter;
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void retryDue() {

        List<Transaction> retryTransactions = transactionRepository.findDueForRetry();
        for(Transaction t : retryTransactions){
            t.retryNow();
            transactionWriter.save(t);
        }
    }
}