package com.nexus.transaction;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionWriter {

     private final TransactionRepository transactionRepository;

    public TransactionWriter(TransactionRepository transactionRepository){
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public Transaction save(Transaction transaction) {
        return transactionRepository.save(transaction);

    }
}