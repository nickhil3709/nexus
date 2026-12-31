package com.nexus.worker;

import com.nexus.bank.BankClient;
import com.nexus.bank.BankResult;
import com.nexus.bank.BankUnavailableException;
import com.nexus.transaction.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import com.nexus.outbox.TransactionReceivedEvent;

import java.util.Optional;

@Component
public class TransactionWorker {

    private static final Logger log = LoggerFactory.getLogger(TransactionWorker.class);

    private final ObjectMapper objectMapper;
    private final TransactionProcessor transactionProcessor;
    private final BankClient bankClient;

    public TransactionWorker(ObjectMapper objectMapper,
                             TransactionProcessor transactionProcessor,
                             BankClient bankClient) {
        this.objectMapper = objectMapper;
        this.transactionProcessor = transactionProcessor;
        this.bankClient = bankClient;
    }

    @KafkaListener(topics = "transactions-received")
    public void onMessage(String message) {
        TransactionReceivedEvent event = objectMapper.readValue(message, TransactionReceivedEvent.class);
        log.info("Received transaction {}", event.transactionId());

        Optional<Transaction> started = transactionProcessor.start(event.transactionId());
        if (started.isEmpty()) {
            log.info("Skipping transaction {}, already handled", event.transactionId());
            return;
        }
        try {
            BankResult result = bankClient.transfer(started.get());
            transactionProcessor.finish(event.transactionId(), result);
            log.info("Transaction {} finished: {}", event.transactionId(), result);
        }catch(BankUnavailableException e){
            transactionProcessor.bankUnavailable(event.transactionId());
            log.warn("Bank unavailable for transaction {}", event.transactionId());
        }

    }

}