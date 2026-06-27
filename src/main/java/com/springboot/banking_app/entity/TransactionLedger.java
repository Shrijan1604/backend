package com.springboot.banking_app.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transaction_ledger")
@EntityListeners({AuditingEntityListener.class, TransactionLedger.ImmutableGuard.class})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TransactionLedger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false, updatable = false)
    private Long accountId;

    @Column(name = "counterparty_account_id", updatable = false)
    private Long counterpartyAccountId;

    @Column(nullable = false, updatable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "transaction_type", length = 50, nullable = false, updatable = false)
    private String transactionType;

    @Column(name = "balance_after", nullable = false, updatable = false, precision = 19, scale = 2)
    private BigDecimal balanceAfter;

    @Column(length = 100, updatable = false)
    private String reference;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @CreatedBy
    @Column(name = "created_by", nullable = false, updatable = false)
    private String createdBy;

    private TransactionLedger(Long accountId, Long counterpartyAccountId, BigDecimal amount,
                              String transactionType, BigDecimal balanceAfter, String reference) {
        this.accountId = accountId;
        this.counterpartyAccountId = counterpartyAccountId;
        this.amount = amount;
        this.transactionType = transactionType;
        this.balanceAfter = balanceAfter;
        this.reference = reference;
    }

    public static TransactionLedger record(Long accountId, Long counterpartyAccountId, double amount,
                                           String transactionType, double balanceAfter, String reference) {
        return new TransactionLedger(accountId, counterpartyAccountId,
                BigDecimal.valueOf(amount), transactionType, BigDecimal.valueOf(balanceAfter), reference);
    }

    public static class ImmutableGuard {
        @PreUpdate
        @PreRemove
        public void blockMutation(TransactionLedger ledger) {
            throw new UnsupportedOperationException("TransactionLedger entries are immutable");
        }
    }
}
