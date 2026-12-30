package com.nexus.transaction;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {


    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public TransactionResponse create(@RequestHeader("X-Source-System") String sourceSystemCode, @Valid @RequestBody CreateTransactionRequest request) {

        return transactionService.create(sourceSystemCode, request);
    }

    @GetMapping("/{id}")
    public TransactionDetails getById(@PathVariable Long id) {

        Transaction transaction = transactionService.getById(id);
        return new TransactionDetails(transaction.getId(), transaction.getReferenceId(),
                transaction.getSourceAccount(), transaction.getDestinationAccount(),
                transaction.getAmount(), transaction.getCurrency(),
                transaction.getTransactionType(), transaction.getStatus(),
                transaction.getCreatedAt());
    }

    @GetMapping
    public PagedModel<TransactionDetails> list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        Page<Transaction> transactions = transactionService.getPage(page, size);
        Page<TransactionDetails> details = transactions.map(TransactionDetails::from);
        return new PagedModel<>(details);
    }
}