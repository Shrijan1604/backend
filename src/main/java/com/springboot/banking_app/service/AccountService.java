package com.springboot.banking_app.service;

import com.springboot.banking_app.dto.*;

import java.util.List;

public interface AccountService {

    AccountResponseDto createAccount(AccountDto accountDto);

    AccountResponseDto getAccountById(Long id);

    AccountResponseDto depositAmount(Long id, double amount);

    AccountResponseDto withdrawAmount(Long id, double amount);

    List<AccountResponseDto> getAllAccounts();

    List<AccountResponseDto> getMyAccounts();

    void deleteAccount(Long id);

    TransferResultDto transferFunds(TransferFundDto transferFundDto);

    List<TransactionDto> getAccountTransactions(Long accountId);

    List<LedgerEntryDto> getAccountLedger(Long accountId);

    List<AccountRevisionDto> getAccountRevisions(Long accountId);
}
