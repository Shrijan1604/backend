package com.springboot.banking_app.dto;

public record AccountResponseDto(
        Long id,
        String accountHolderName,
        double balance,
        String maskedAccountNumber,
        String maskedSsn
) {
}
