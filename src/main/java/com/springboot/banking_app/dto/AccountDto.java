package com.springboot.banking_app.dto;

public record AccountDto(Long id, String accountHolderName, double balance, String ssn) {
    public AccountDto(Long id, String accountHolderName, double balance) {
        this(id, accountHolderName, balance, null);
    }
}
