package com.nexus.transaction;


import com.nexus.system.SourceSystem;
import com.nexus.system.SourceSystemRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {


    private final TransactionRepository transactionRepository;
    private final SourceSystemRepository sourceSystemRepository;
    private final StatusChangeRepository statusChangeRepository;
    private final TransactionWriter transactionWriter;

    public TransactionService(TransactionRepository transactionRepository,
                              SourceSystemRepository sourceSystemRepository,
                              StatusChangeRepository statusChangeRepository,
                              TransactionWriter transactionWriter
    ) {
        this.transactionRepository = transactionRepository;
        this.sourceSystemRepository = sourceSystemRepository;
        this.statusChangeRepository = statusChangeRepository;
        this.transactionWriter = transactionWriter;
    }


    public TransactionResponse create(String sourceSystemCode, CreateTransactionRequest request) {

        SourceSystem sourceSystem = sourceSystemRepository
                .findByCodeAndActiveTrue(sourceSystemCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Source system not found"));

        Optional<Transaction> existing = transactionRepository.findBySourceSystemAndReferenceId(sourceSystem, request.referenceId());
        if (existing.isPresent()) {
            Transaction original = existing.get();
            return replyWithOriginal(original, request);
        }
        Transaction transaction = new Transaction(sourceSystem, request.referenceId(), request.sourceAccount(), request.destinationAccount(), request.amount(), request.currency(), request.transactionType());

        try {
            Transaction saved = transactionWriter.save(transaction);

            return new TransactionResponse(saved.getId(), saved.getStatus(), "Transaction received");
        } catch (DataIntegrityViolationException e) {
            Transaction original = transactionRepository
                    .findBySourceSystemAndReferenceId(sourceSystem, request.referenceId())
                    .orElseThrow(() -> e);
            return replyWithOriginal(original, request);
        }
    }

    private TransactionResponse replyWithOriginal(Transaction original, CreateTransactionRequest request) {
        if (!original.matches(request)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Reference ID already used for a transaction with different details");
        }
        return new TransactionResponse(original.getId(), original.getStatus(), "Transaction already exists");

    }


    public Transaction getById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));

    }

    public Page<Transaction> getPage(int page, int size) {
        Sort newestFirst = Sort.by("id").descending();
        return transactionRepository.findAll(PageRequest.of(page, size, newestFirst));
    }

    @Transactional
    public Transaction retry(Long id) {
        Transaction transaction = transactionRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));

        try {
            transaction.retryManually();
        }catch(IllegalStateException e){
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
        return transactionWriter.save(transaction);
    }


    public List<StatusChange> getHistory(Long id) {
            getById(id);
            return statusChangeRepository.findByTransactionIdOrderById(id);
    }


    public Page<Transaction> getPage(int page, int size, TransactionStatus status, String search) {
        Sort newestFirst = Sort.by("id").descending();
        return transactionRepository.search(status, search, PageRequest.of(page, size, newestFirst));
    }


}