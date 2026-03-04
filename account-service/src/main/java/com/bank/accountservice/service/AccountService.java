package com.bank.accountservice.service;

import com.bank.accountservice.model.dto.AccountDto;

import java.util.List;

public interface AccountService {

    AccountDto createAccount(AccountDto accountDto);

    List<AccountDto> getAllAccounts();

    AccountDto getAccountById(Long id);

    AccountDto getAccountByNumber(String accountNumber);

    AccountDto updateAccount(Long id, AccountDto accountDto);

    AccountDto partialUpdateAccount(Long id, AccountDto accountDto);

    void deleteAccount(Long id);
}
