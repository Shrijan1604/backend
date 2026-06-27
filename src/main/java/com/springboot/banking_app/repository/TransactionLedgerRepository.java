package com.springboot.banking_app.repository;

import com.springboot.banking_app.entity.TransactionLedger;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionLedgerRepository extends JpaRepository<TransactionLedger, Long> {
    List<TransactionLedger> findByAccountIdOrderByCreatedAtDesc(Long accountId);
}
