package com.nexus.transaction;

import com.nexus.system.SourceSystem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findBySourceSystemAndReferenceId(SourceSystem sourceSystem, String referenceId);
}