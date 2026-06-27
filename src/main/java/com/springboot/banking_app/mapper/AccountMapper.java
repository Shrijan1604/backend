package com.springboot.banking_app.mapper;

import com.springboot.banking_app.dto.AccountDto;
import com.springboot.banking_app.dto.AccountResponseDto;
import com.springboot.banking_app.entity.Account;
import com.springboot.banking_app.util.MaskingUtil;

public final class AccountMapper {

    private AccountMapper() {
    }

    public static Account mapToAccount(AccountDto accountDto) {
        Account account = new Account();
        account.setId(accountDto.id());
        account.setAccountHolderName(accountDto.accountHolderName());
        account.setBalance(accountDto.balance());
        account.setSsn(accountDto.ssn());
        return account;
    }

    public static AccountResponseDto mapToResponseDto(Account account) {
        return new AccountResponseDto(
                account.getId(),
                account.getAccountHolderName(),
                account.getBalance(),
                MaskingUtil.mask(account.getAccountNumber()),
                MaskingUtil.mask(account.getSsn())
        );
    }
}
