package com.springboot.banking_app.dto;

import java.time.LocalDateTime;

public record LedgerEntryDto(
        Long id,
        Long accountId,
        Long counterpartyAccountId,
        double amount,
        String transactionType,
        double balanceAfter,
        String reference,
        String maskedAccountNumber,
        LocalDateTime createdAt,
        String createdBy
) {
}
