package com.nexus.transaction;

import com.nexus.outbox.OutboxEvent;
import com.nexus.outbox.OutboxEventRepository;
import com.nexus.outbox.TransactionReceivedEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;


@Service
public class TransactionWriter {

    private final TransactionRepository transactionRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public TransactionWriter(TransactionRepository transactionRepository,
                             OutboxEventRepository outboxEventRepository,
                             ObjectMapper objectMapper) {
        this.transactionRepository = transactionRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }


    @Transactional
    public Transaction save(Transaction transaction) {

        Transaction saved = transaction;
        if (transaction.getId() == null) {
            saved = transactionRepository.save(transaction);
        }

        TransactionReceivedEvent receivedEvent = new TransactionReceivedEvent(saved.getId(), saved.getReferenceId());
        String payload = objectMapper.writeValueAsString(receivedEvent);
        OutboxEvent event = new OutboxEvent(saved, "TRANSACTION_RECEIVED", payload);
        outboxEventRepository.save(event);
        return saved;
    }
}