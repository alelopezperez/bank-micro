package com.bank.accountservice.service;

import com.bank.accountservice.exception.BusinessException;
import com.bank.accountservice.exception.ResourceNotFoundException;
import com.bank.accountservice.model.dto.AccountDto;
import com.bank.accountservice.model.entity.Account;
import com.bank.accountservice.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    @Override
    @Transactional
    public AccountDto createAccount(AccountDto accountDto) {
        log.info("Creating account: {}", accountDto.getAccountNumber());

        if (accountRepository.existsByAccountNumber(accountDto.getAccountNumber())) {
            throw new BusinessException("Account number already exists: " + accountDto.getAccountNumber());
        }

        Account account = mapToEntity(accountDto);
        account.setCurrentBalance(accountDto.getInitialBalance());
        Account saved = accountRepository.save(account);
        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountDto> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AccountDto getAccountById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
        return mapToDto(account);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountDto getAccountByNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with number: " + accountNumber));
        return mapToDto(account);
    }

    @Override
    @Transactional
    public AccountDto updateAccount(Long id, AccountDto accountDto) {
        Account existing = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));

        if (!existing.getAccountNumber().equals(accountDto.getAccountNumber())
                && accountRepository.existsByAccountNumber(accountDto.getAccountNumber())) {
            throw new BusinessException("Account number already exists: " + accountDto.getAccountNumber());
        }

        existing.setAccountNumber(accountDto.getAccountNumber());
        existing.setAccountType(accountDto.getAccountType());
        existing.setInitialBalance(accountDto.getInitialBalance());
        existing.setStatus(accountDto.getStatus());
        existing.setClientId(accountDto.getClientId());

        return mapToDto(accountRepository.save(existing));
    }

    @Override
    @Transactional
    public AccountDto partialUpdateAccount(Long id, AccountDto accountDto) {
        Account existing = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));

        if (accountDto.getAccountType() != null) existing.setAccountType(accountDto.getAccountType());
        if (accountDto.getStatus() != null) existing.setStatus(accountDto.getStatus());

        return mapToDto(accountRepository.save(existing));
    }

    @Override
    @Transactional
    public void deleteAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
        accountRepository.delete(account);
    }

    private Account mapToEntity(AccountDto dto) {
        Account account = new Account();
        account.setAccountNumber(dto.getAccountNumber());
        account.setAccountType(dto.getAccountType());
        account.setInitialBalance(dto.getInitialBalance());
        account.setCurrentBalance(dto.getInitialBalance());
        account.setStatus(dto.getStatus());
        account.setClientId(dto.getClientId());
        return account;
    }

    AccountDto mapToDto(Account account) {
        AccountDto dto = new AccountDto();
        dto.setId(account.getId());
        dto.setAccountNumber(account.getAccountNumber());
        dto.setAccountType(account.getAccountType());
        dto.setInitialBalance(account.getInitialBalance());
        dto.setCurrentBalance(account.getCurrentBalance());
        dto.setStatus(account.getStatus());
        dto.setClientId(account.getClientId());
        return dto;
    }
}
