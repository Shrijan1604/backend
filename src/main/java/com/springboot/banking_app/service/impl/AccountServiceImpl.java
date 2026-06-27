package com.springboot.banking_app.service.impl;

import com.springboot.banking_app.dto.*;
import com.springboot.banking_app.entity.Account;
import com.springboot.banking_app.entity.Transaction;
import com.springboot.banking_app.entity.TransactionLedger;
import com.springboot.banking_app.entity.User;
import com.springboot.banking_app.exception.AccountException;
import com.springboot.banking_app.exception.AuthException;
import com.springboot.banking_app.mapper.AccountMapper;
import com.springboot.banking_app.repository.AccountRepository;
import com.springboot.banking_app.repository.TransactionLedgerRepository;
import com.springboot.banking_app.repository.TransactionRepository;
import com.springboot.banking_app.repository.UserRepository;
import com.springboot.banking_app.security.TotpService;
import com.springboot.banking_app.service.AccountAuditService;
import com.springboot.banking_app.service.AccountService;
import com.springboot.banking_app.service.external.NotificationService;
import com.springboot.banking_app.service.external.PaymentGatewayService;
import com.springboot.banking_app.util.AccountNumberGenerator;
import com.springboot.banking_app.util.MaskingUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionLedgerRepository transactionLedgerRepository;
    private final UserRepository userRepository;
    private final PaymentGatewayService paymentGatewayService;
    private final NotificationService notificationService;
    private final AccountAuditService accountAuditService;
    private final TotpService totpService;

    @Value("${app.transfer.mfa-threshold}")
    private double transferMfaThreshold;

    private static final String TRANSACTION_TYPE_DEPOSIT = "DEPOSIT";
    private static final String TRANSACTION_TYPE_WITHDRAW = "WITHDRAW";
    private static final String TRANSACTION_TYPE_TRANSFER = "TRANSFER";

    public AccountServiceImpl(AccountRepository accountRepository,
                              TransactionRepository transactionRepository,
                              TransactionLedgerRepository transactionLedgerRepository,
                              UserRepository userRepository,
                              PaymentGatewayService paymentGatewayService,
                              NotificationService notificationService,
                              AccountAuditService accountAuditService,
                              TotpService totpService) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.transactionLedgerRepository = transactionLedgerRepository;
        this.userRepository = userRepository;
        this.paymentGatewayService = paymentGatewayService;
        this.notificationService = notificationService;
        this.accountAuditService = accountAuditService;
        this.totpService = totpService;
    }

    @Override
    @Transactional
    public AccountResponseDto createAccount(AccountDto accountDto) {
        Account account = AccountMapper.mapToAccount(accountDto);
        account.setUserId(getCurrentUserIdOrNull());
        account.setAccountNumber(AccountNumberGenerator.generate());
        Account savedAccount = accountRepository.save(account);
        return AccountMapper.mapToResponseDto(savedAccount);
    }

    @Override
    public AccountResponseDto getAccountById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountException("Account with ID " + id + " not found."));
        return AccountMapper.mapToResponseDto(account);
    }

    @Override
    @Transactional
    public AccountResponseDto depositAmount(Long id, double amount) {
        validatePositiveAmount(amount);
        Account account = accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new AccountException("Account with ID " + id + " not found."));
        account.setBalance(account.getBalance() + amount);
        Account saved = accountRepository.save(account);
        logTransaction(id, amount, TRANSACTION_TYPE_DEPOSIT);
        recordLedger(id, null, amount, TRANSACTION_TYPE_DEPOSIT, saved.getBalance(), "DEP-" + id);
        return AccountMapper.mapToResponseDto(saved);
    }

    @Override
    @Transactional
    public AccountResponseDto withdrawAmount(Long id, double amount) {
        validatePositiveAmount(amount);
        verifyAccountOwnership(id);
        Account account = accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new AccountException("Account with ID " + id + " not found."));
        if (account.getBalance() < amount) {
            throw new RuntimeException("Insufficient Amount.");
        }
        account.setBalance(account.getBalance() - amount);
        Account saved = accountRepository.save(account);
        logTransaction(id, amount, TRANSACTION_TYPE_WITHDRAW);
        recordLedger(id, null, amount, TRANSACTION_TYPE_WITHDRAW, saved.getBalance(), "WDR-" + id);
        return AccountMapper.mapToResponseDto(saved);
    }

    @Override
    public List<AccountResponseDto> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(AccountMapper::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountResponseDto> getMyAccounts() {
        Long userId = getCurrentUserIdOrNull();
        if (userId == null) {
            throw new AccessDeniedException("Authentication required");
        }
        return accountRepository.findByUserId(userId).stream()
                .map(AccountMapper::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteAccount(Long id) {
        if (!accountRepository.existsById(id)) {
            throw new AccountException("Account with ID " + id + " not found.");
        }
        accountRepository.deleteById(id);
    }

    @Override
    @Transactional
    public TransferResultDto transferFunds(TransferFundDto transferFundDto) {
        validatePositiveAmount(transferFundDto.amount());
        verifyAccountOwnership(transferFundDto.fromAccountId());
        verifyHighValueTotp(transferFundDto);

        if (transferFundDto.fromAccountId().equals(transferFundDto.toAccountId())) {
            throw new AccountException("Source and destination accounts must be different.");
        }

        Long firstId = Math.min(transferFundDto.fromAccountId(), transferFundDto.toAccountId());
        Long secondId = Math.max(transferFundDto.fromAccountId(), transferFundDto.toAccountId());

        Account first = accountRepository.findByIdForUpdate(firstId)
                .orElseThrow(() -> new AccountException("Account not found: " + firstId));
        Account second = accountRepository.findByIdForUpdate(secondId)
                .orElseThrow(() -> new AccountException("Account not found: " + secondId));

        Account fromAccount = transferFundDto.fromAccountId().equals(firstId) ? first : second;
        Account toAccount = transferFundDto.toAccountId().equals(firstId) ? first : second;

        if (fromAccount.getBalance() < transferFundDto.amount()) {
            throw new RuntimeException("Insufficient Amount");
        }

        Map<String, Object> paymentResult = paymentGatewayService.processPayment(
                transferFundDto.amount(), fromAccount.getId(), toAccount.getId());

        fromAccount.setBalance(fromAccount.getBalance() - transferFundDto.amount());
        toAccount.setBalance(toAccount.getBalance() + transferFundDto.amount());
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        logTransaction(fromAccount.getId(), transferFundDto.amount(), TRANSACTION_TYPE_TRANSFER + "_OUT");
        logTransaction(toAccount.getId(), transferFundDto.amount(), TRANSACTION_TYPE_TRANSFER + "_IN");
        recordLedger(fromAccount.getId(), toAccount.getId(), transferFundDto.amount(),
                TRANSACTION_TYPE_TRANSFER, fromAccount.getBalance(), String.valueOf(paymentResult.get("transactionRef")));
        recordLedger(toAccount.getId(), fromAccount.getId(), transferFundDto.amount(),
            TRANSACTION_TYPE_TRANSFER, toAccount.getBalance(), String.valueOf(paymentResult.get("transactionRef")));

        User user = userRepository.findById(fromAccount.getUserId()).orElse(null);
        Map<String, Object> notificationResult = Map.of("status", "SKIPPED");
        if (user != null) {
            notificationResult = notificationService.sendTransactionNotification(
                    user.getEmail(),
                    "Transfer of " + transferFundDto.amount() + " completed");
        }

        return new TransferResultDto(
                "Money Transferred Successfully",
                String.valueOf(paymentResult.get("status")),
                String.valueOf(paymentResult.get("message")),
                String.valueOf(notificationResult.get("status"))
        );
    }

    @Override
    public List<TransactionDto> getAccountTransactions(Long accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountException("Account with ID " + accountId + " not found.");
        }
        return transactionRepository.findByAccountIdOrderByTimestampDesc(accountId).stream()
                .map(this::convertEntityToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<LedgerEntryDto> getAccountLedger(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountException("Account with ID " + accountId + " not found."));
        String masked = MaskingUtil.mask(account.getAccountNumber());
        return transactionLedgerRepository.findByAccountIdOrderByCreatedAtDesc(accountId).stream()
                .map(entry -> new LedgerEntryDto(
                        entry.getId(), entry.getAccountId(), entry.getCounterpartyAccountId(),
                        entry.getAmount().doubleValue(), entry.getTransactionType(),
                        entry.getBalanceAfter().doubleValue(),
                        entry.getReference(), masked, entry.getCreatedAt(), entry.getCreatedBy()))
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountRevisionDto> getAccountRevisions(Long accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountException("Account with ID " + accountId + " not found.");
        }
        return accountAuditService.getRevisions(accountId);
    }

    private void verifyHighValueTotp(TransferFundDto transferFundDto) {
        if (transferFundDto.amount() < transferMfaThreshold) {
            return;
        }
        User user = getCurrentUser();
        if (!user.isMfaEnabled()) {
            throw new AuthException("MFA must be enabled for transfers over " + transferMfaThreshold);
        }
        if (transferFundDto.totpCode() == null || transferFundDto.totpCode().isBlank()) {
            throw new AuthException("TOTP code required for high-value transfers");
        }
        try {
            int code = Integer.parseInt(transferFundDto.totpCode());
            if (!totpService.verifyCode(user.getTotpSecret(), code)) {
                throw new AuthException("Invalid TOTP code for high-value transfer");
            }
        } catch (NumberFormatException e) {
            throw new AuthException("Invalid TOTP code format");
        }
    }

    private void recordLedger(Long accountId, Long counterpartyId, double amount,
                              String type, double balanceAfter, String reference) {
        transactionLedgerRepository.save(
                TransactionLedger.record(accountId, counterpartyId, amount, type, balanceAfter, reference));
    }

    private void logTransaction(Long accountId, double amount, String transactionType) {
        Transaction transaction = new Transaction();
        transaction.setAccountId(accountId);
        transaction.setTransactionId(UUID.randomUUID().toString());
        transaction.setAmount(BigDecimal.valueOf(amount));
        transaction.setTransactionType(transactionType);
        transaction.setTimestamp(LocalDateTime.now());
        transactionRepository.save(transaction);
    }

    private void validatePositiveAmount(double amount) {
        if (amount <= 0) {
            throw new AccountException("Amount must be greater than zero.");
        }
    }

    private TransactionDto convertEntityToDto(Transaction transaction) {
        return new TransactionDto(
                transaction.getId(),
                transaction.getAccountId(),
                transaction.getAmount().doubleValue(),
                transaction.getTransactionType(),
                transaction.getTimestamp()
        );
    }

    private Long getCurrentUserIdOrNull() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        return userRepository.findByEmail(authentication.getName()).map(User::getId).orElse(null);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new AuthException("User not found"));
    }

    private void verifyAccountOwnership(Long accountId) {
        Long currentUserId = getCurrentUserIdOrNull();
        if (currentUserId == null) {
            throw new AccessDeniedException("Authentication required to access this account.");
        }
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountException("Account with ID " + accountId + " not found."));
        if (account.getUserId() == null || !account.getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("You can only operate on your own account.");
        }
    }
}
