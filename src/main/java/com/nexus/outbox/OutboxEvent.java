package com.nexus.outbox;

import com.nexus.transaction.Transaction;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "outbox_events")
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_id", nullable = false)
    private Transaction transaction;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(nullable = false)
    private String payload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "sent_at")
    private Instant sentAt;

    protected OutboxEvent() {
    }

    public OutboxEvent(Transaction transaction, String eventType, String payload) {
        this.transaction = transaction;
        this.eventType = eventType;
        this.payload = payload;
    }

    public Instant getSentAt() {
        return sentAt;
    }

    public String getPayload() {
        return payload;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    public void markSent() {
        sentAt = Instant.now();
    }
}