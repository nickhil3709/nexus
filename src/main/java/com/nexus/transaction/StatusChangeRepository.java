package com.nexus.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface StatusChangeRepository extends JpaRepository<StatusChange, Long> {

    List<StatusChange> findByTransactionIdOrderById(Long transactionId);
}
