package com.nexus.transaction;

import com.nexus.system.SourceSystem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findBySourceSystemAndReferenceId(SourceSystem sourceSystem, String referenceId);
    @Query(value = """
        SELECT * FROM transactions
        WHERE status = 'RETRY_SCHEDULED' AND next_retry_at <= now()
        ORDER BY next_retry_at
        LIMIT 50
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    List<Transaction> findDueForRetry();
}