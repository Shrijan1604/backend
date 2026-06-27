package com.springboot.banking_app.dto;

public record TransferFundDto(
        Long fromAccountId,
        Long toAccountId,
        double amount,
        String totpCode
) {
}
