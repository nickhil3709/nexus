package com.nexus.transaction;

import com.nexus.common.ApiExceptionHandler;
import com.nexus.system.SourceSystem;
import com.nexus.system.SourceSystemRepository;
import com.nexus.transaction.CreateTransactionRequest;
import com.nexus.transaction.TransactionResponse;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


import java.util.Optional;

@Service
public class TransactionService {


    private final TransactionRepository transactionRepository;
    private final SourceSystemRepository sourceSystemRepository;
    public TransactionService(TransactionRepository transactionRepository,
                              SourceSystemRepository sourceSystemRepository
                              ){
            this.transactionRepository = transactionRepository;
            this.sourceSystemRepository = sourceSystemRepository;
    }

    @Transactional
    public TransactionResponse create(String sourceSystemCode, CreateTransactionRequest request) {

        SourceSystem sourceSystem = sourceSystemRepository
                .findByCodeAndActiveTrue(sourceSystemCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Source system not found"));

        Optional<Transaction> existing = transactionRepository.findBySourceSystemAndReferenceId(sourceSystem,request.referenceId());
        if(existing.isPresent()){
            Transaction original = existing.get();
            if(!original.matches(request)){
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Reference ID already used for a transaction with different details");
            }
            return new TransactionResponse(existing.get().getId(),existing.get().getStatus(),"Transaction already exists");
        }
        Transaction transaction = new Transaction(sourceSystem,request.referenceId(),request.sourceAccount(), request.destinationAccount(),request.amount(),request.currency(),request.transactionType());
        Transaction saved = transactionRepository.save(transaction);

        return new TransactionResponse(saved.getId(), saved.getStatus(),"Transaction received");
    }


}