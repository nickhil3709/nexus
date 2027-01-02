package com.nexus.transaction;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;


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

    @PostMapping("/{id}/retry")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public TransactionDetails retry(@PathVariable Long id){
        Transaction transaction = transactionService.retry(id);
        return TransactionDetails.from(transaction);
    }

    @GetMapping("/{id}")
    public TransactionDetails getById(@PathVariable Long id) {

        Transaction transaction = transactionService.getById(id);
        return TransactionDetails.from(transaction);
    }

    @GetMapping
    public PagedModel<TransactionDetails> list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(required = false) TransactionStatus status,
            @RequestParam(defaultValue = "") String search
            ) {
        Page<Transaction> transactions = transactionService.getPage(page, size, status, search);
        Page<TransactionDetails> details = transactions.map(TransactionDetails::from);
        return new PagedModel<>(details);
    }

    @GetMapping("/{id}/history")
    public List<StatusChangeDetails> history(@PathVariable Long id) {
      return transactionService.getHistory(id).stream()
                .map(StatusChangeDetails::from)
                .toList();
    }
}