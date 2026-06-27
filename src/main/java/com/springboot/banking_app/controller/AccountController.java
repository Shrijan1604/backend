package com.springboot.banking_app.controller;

import com.springboot.banking_app.dto.*;
import com.springboot.banking_app.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("create")
    public ResponseEntity<AccountResponseDto> addAccount(@RequestBody AccountDto accountDto) {
        return new ResponseEntity<>(accountService.createAccount(accountDto), HttpStatus.CREATED);
    }

    @GetMapping("me")
    public ResponseEntity<List<AccountResponseDto>> getMyAccounts() {
        return ResponseEntity.ok(accountService.getMyAccounts());
    }

    @GetMapping("{id}")
    public ResponseEntity<AccountResponseDto> getAccountById(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccountById(id));
    }

    @PutMapping("/{id}/deposit")
    public ResponseEntity<AccountResponseDto> deposit(@PathVariable Long id,
                                                       @RequestBody Map<String, Double> request) {
        return ResponseEntity.ok(accountService.depositAmount(id, request.get("amount")));
    }

    @PutMapping("/{id}/withdraw")
    public ResponseEntity<AccountResponseDto> withdraw(@PathVariable Long id,
                                                      @RequestBody Map<String, Double> request) {
        return ResponseEntity.ok(accountService.withdrawAmount(id, request.get("amount")));
    }

    @GetMapping
    public ResponseEntity<List<AccountResponseDto>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAccountById(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.ok("Account Deleted Successfully!");
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransferResultDto> transferFund(@RequestBody TransferFundDto transferFundDto) {
        return ResponseEntity.ok(accountService.transferFunds(transferFundDto));
    }

    @GetMapping("/{id}/transaction")
    public ResponseEntity<List<TransactionDto>> fetchAccountTransactions(@PathVariable("id") Long accountId) {
        return ResponseEntity.ok(accountService.getAccountTransactions(accountId));
    }

    @GetMapping("/{id}/ledger")
    public ResponseEntity<List<LedgerEntryDto>> fetchAccountLedger(@PathVariable("id") Long accountId) {
        return ResponseEntity.ok(accountService.getAccountLedger(accountId));
    }

    @GetMapping("/{id}/revisions")
    public ResponseEntity<List<AccountRevisionDto>> fetchAccountRevisions(@PathVariable("id") Long accountId) {
        return ResponseEntity.ok(accountService.getAccountRevisions(accountId));
    }
}
