package com.nexus.outbox;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Component
public class OutboxPublisher {

    private static final String TOPIC = "transactions-received";

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxPublisher(OutboxEventRepository outboxEventRepository,
                           KafkaTemplate<String, String> kafkaTemplate) {
        this.outboxEventRepository = outboxEventRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelay = 2000)
    @Transactional
    public void publishUnsent() throws Exception {
        for (OutboxEvent event : outboxEventRepository.findUnsent()) {
            String key = event.getTransaction().getId().toString();
            String payload = event.getPayload();
            kafkaTemplate.send(TOPIC, key, payload).get(10, TimeUnit.SECONDS);
            event.markSent();
        }
    }
}
