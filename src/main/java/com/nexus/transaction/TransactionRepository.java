package com.nexus.transaction;

import com.nexus.system.SourceSystem;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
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


    @Query(value = """
        SELECT * FROM transactions
        WHERE status = 'PROCESSING' AND processing_started_at < now() - interval '1 minute'
        ORDER BY processing_started_at
        LIMIT 50
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    List<Transaction> findStuck();


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Transaction t WHERE t.id = :id")
    Optional<Transaction> findByIdForUpdate(Long id);


    @Query("""
    SELECT t FROM Transaction t
    WHERE (:status IS NULL OR t.status = :status)
      AND (t.referenceId LIKE concat(:search, '%')
      OR   t.sourceAccount LIKE concat(:search,'%')
      OR   t.destinationAccount LIKE concat(:search,'%')
          )
    """)
    Page<Transaction> search(TransactionStatus status, String search, Pageable pageable);
}