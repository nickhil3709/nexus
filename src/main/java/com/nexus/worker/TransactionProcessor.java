package com.nexus.worker;

import com.nexus.bank.BankResult;
import com.nexus.transaction.Transaction;
import com.nexus.transaction.TransactionRepository;
import com.nexus.transaction.TransactionStatus;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionProcessor {

    private final TransactionRepository transactionRepository;

    public TransactionProcessor(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public Optional<Transaction> start(Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId).orElseThrow();

        if (transaction.getStatus() != TransactionStatus.RECEIVED) {
            return Optional.empty();
        }

        transaction.changeStatus(TransactionStatus.PROCESSING);
        return Optional.of(transaction);
    }

    @Transactional
    public void finish(Long transactionId, BankResult result) {

        Transaction transaction = transactionRepository.findById(transactionId).orElseThrow();

        if (result == BankResult.APPROVED) {
            transaction.changeStatus(TransactionStatus.COMPLETED);
        } else {
            transaction.changeStatus(TransactionStatus.FAILED);
        }
    }

    @Transactional
    public void bankUnavailable(Long transactionId){
         Transaction transaction = transactionRepository.findById(transactionId).orElseThrow();
         transaction.recordBankFailure();
    }
}
