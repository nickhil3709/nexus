package com.nexus.transaction;

import com.nexus.system.SourceSystem;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "transactions")
public class Transaction {

    private static final int MAX_ATTEMPTS = 4;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_system_id", nullable = false)
    private SourceSystem sourceSystem;

    @Column(nullable = false, length = 100)
    private String referenceId;

    @Column(nullable = false, length = 34)
    private String sourceAccount;

    @Column(nullable = false, length = 34)
    private String destinationAccount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, length = 20)
    private String transactionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransactionStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;


    private Instant processingStartedAt;


    private int failedAttempts;
    private Instant nextRetryAt;


    @OneToMany(mappedBy = "transaction", cascade = CascadeType.PERSIST)
    private List<StatusChange> history = new ArrayList<>();

    public Transaction(SourceSystem sourceSystem, String referenceId, String sourceAccount,
                       String destinationAccount, BigDecimal amount, String currency,
                       String transactionType) {
        this.sourceSystem = sourceSystem;
        this.referenceId = referenceId;
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.amount = amount;
        this.currency = currency;
        this.transactionType = transactionType;
        this.status = TransactionStatus.RECEIVED;
        this.createdAt = Instant.now();
        history.add(new StatusChange(this, status));
    }

    public Long getId() {
        return id;
    }

    public SourceSystem getSourceSystem() {
        return sourceSystem;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public String getSourceAccount() {
        return sourceAccount;
    }

    public String getDestinationAccount() {
        return destinationAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean matches(CreateTransactionRequest request) {
        return sourceAccount.equals(request.sourceAccount())
                && destinationAccount.equals(request.destinationAccount())
                && amount.compareTo(request.amount()) == 0
                && currency.equals(request.currency())
                && transactionType.equals(request.transactionType());
    }

    public void changeStatus(TransactionStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Cannot move from " + status + " to " + next);
        }
        status = next;
        history.add(new StatusChange(this, status));

        if (status == TransactionStatus.PROCESSING) {
            processingStartedAt = Instant.now();
        }
    }

    public void retryManually() {
        if (status != TransactionStatus.DEAD_LETTERED) {
            throw new IllegalStateException("Only DEAD_LETTERED payments can be retried");
        }
        failedAttempts = 0;
        retryNow();
    }

    public void recordBankFailure() {
        failedAttempts++;
        if (failedAttempts >= MAX_ATTEMPTS) {
            changeStatus(TransactionStatus.DEAD_LETTERED);
            return;
        }
        changeStatus(TransactionStatus.RETRY_SCHEDULED);
        long seconds = 10L << (failedAttempts - 1);
        nextRetryAt = Instant.now().plusSeconds(seconds);


    }

    public void retryNow() {
        changeStatus(TransactionStatus.RECEIVED);
        nextRetryAt = null;

    }

    protected Transaction() {

    }


}