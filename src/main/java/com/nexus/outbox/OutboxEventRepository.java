package com.nexus.outbox;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {
    long countByTransactionReferenceId(String referenceId);
}