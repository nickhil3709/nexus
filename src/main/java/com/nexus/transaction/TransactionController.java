package com.nexus.transaction;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {


      private final TransactionService transactionService;
    public TransactionController(TransactionService transactionService){
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public TransactionResponse create(@RequestHeader("X-Source-System") String sourceSystemCode,TransactionResponse transactionResponse, @Valid @RequestBody CreateTransactionRequest request) {
        // one line: call the service
        return transactionService.create(sourceSystemCode,request);
    }
}