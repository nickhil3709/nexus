package com.nexus.transaction;


import com.nexus.transaction.Transaction;
import jakarta.persistence.*;

import java.time.Instant;


@Entity
@Table(name = "status_changes")
public class StatusChange {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_id", nullable = false)
    private Transaction transaction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransactionStatus status;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt = Instant.now();


    protected StatusChange() {
    }

    public StatusChange(Transaction transaction, TransactionStatus status) {
        this.transaction = transaction;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Instant getChangedAt() {
        return changedAt;
    }

    public TransactionStatus getStatus() {
        return status;
    }
}
