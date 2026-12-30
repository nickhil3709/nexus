package com.nexus.outbox;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {
    long countByTransactionReferenceId(String referenceId);

    @Query(value = """
        SELECT * FROM outbox_events
        WHERE SENT_AT IS NULL
        ORDER BY id
        LIMIT 50
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    List<OutboxEvent> findUnsent();
}