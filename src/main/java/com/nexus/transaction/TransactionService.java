package com.nexus.transaction;

import com.nexus.common.ApiExceptionHandler;
import com.nexus.system.SourceSystem;
import com.nexus.system.SourceSystemRepository;
import com.nexus.transaction.CreateTransactionRequest;
import com.nexus.transaction.TransactionResponse;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Service
public class TransactionService {

    // two final repository fields, set in the constructor
    private TransactionRepository transactionRepository;
    private SourceSystemRepository sourceSystemRepository;
    public TransactionService(TransactionRepository transactionRepository,
                              SourceSystemRepository sourceSystemRepository
                              ){
            this.transactionRepository = transactionRepository;
            this.sourceSystemRepository = sourceSystemRepository;
    }

    @Transactional
    public TransactionResponse create(String sourceSystemCode, CreateTransactionRequest request) {
        // 1. find the source system, or throw
        SourceSystem sourceSystem = sourceSystemRepository
                .findByCodeAndActiveTrue(sourceSystemCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Source system not found"));
        // 2. build and save the transaction
        Transaction transaction = new Transaction(sourceSystem,request.referenceId(),request.sourceAccount(), request.destinationAccount(),request.amount(),request.currency(),request.transactionType());
        Transaction saved = transactionRepository.save(transaction);
        // 3. return the response
        return new TransactionResponse(saved.getId(), saved.getStatus(),"Transaction received");
    }
}