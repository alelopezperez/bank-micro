package com.bank.accountservice;

import com.bank.accountservice.exception.InsufficientBalanceException;
import com.bank.accountservice.exception.ResourceNotFoundException;
import com.bank.accountservice.messaging.ClientServiceClient;
import com.bank.accountservice.model.dto.ClientInfoDto;
import com.bank.accountservice.model.dto.MovementDto;
import com.bank.accountservice.model.entity.Account;
import com.bank.accountservice.model.entity.Movement;
import com.bank.accountservice.repository.AccountRepository;
import com.bank.accountservice.repository.MovementRepository;
import com.bank.accountservice.service.MovementServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Movement Service Unit Tests")
class MovementServiceTest {

    @Mock
    private MovementRepository movementRepository;

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private ClientServiceClient clientServiceClient;

    @InjectMocks
    private MovementServiceImpl movementService;

    private Account account;

    @BeforeEach
    void setUp() {
        account = new Account();
        account.setId(1L);
        account.setAccountNumber("478758");
        account.setAccountType("Savings");
        account.setInitialBalance(new BigDecimal("2000.00"));
        account.setCurrentBalance(new BigDecimal("2000.00"));
        account.setStatus(true);
        account.setClientId("JL001");
    }

    @Test
    @DisplayName("Should register a withdrawal movement successfully")
    void registerMovement_Withdrawal_Success() {
        MovementDto movementDto = new MovementDto();
        movementDto.setAccountNumber("478758");
        movementDto.setValue(new BigDecimal("-575.00"));
        movementDto.setMovementType("WITHDRAWAL");
        movementDto.setDate(LocalDate.now());

        Movement savedMovement = new Movement();
        savedMovement.setId(1L);
        savedMovement.setDate(LocalDate.now());
        savedMovement.setMovementType("WITHDRAWAL");
        savedMovement.setValue(new BigDecimal("-575.00"));
        savedMovement.setBalance(new BigDecimal("1425.00"));
        savedMovement.setAccount(account);

        when(accountRepository.findByAccountNumber("478758")).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        when(movementRepository.save(any(Movement.class))).thenReturn(savedMovement);

        MovementDto result = movementService.registerMovement(movementDto);

        assertThat(result).isNotNull();
        assertThat(result.getValue()).isEqualByComparingTo(new BigDecimal("-575.00"));
        assertThat(result.getBalance()).isEqualByComparingTo(new BigDecimal("1425.00"));
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    @DisplayName("Should register a deposit movement successfully")
    void registerMovement_Deposit_Success() {
        MovementDto movementDto = new MovementDto();
        movementDto.setAccountNumber("478758");
        movementDto.setValue(new BigDecimal("600.00"));
        movementDto.setMovementType("DEPOSIT");
        movementDto.setDate(LocalDate.now());

        Movement savedMovement = new Movement();
        savedMovement.setId(2L);
        savedMovement.setDate(LocalDate.now());
        savedMovement.setMovementType("DEPOSIT");
        savedMovement.setValue(new BigDecimal("600.00"));
        savedMovement.setBalance(new BigDecimal("2600.00"));
        savedMovement.setAccount(account);

        when(accountRepository.findByAccountNumber("478758")).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        when(movementRepository.save(any(Movement.class))).thenReturn(savedMovement);

        MovementDto result = movementService.registerMovement(movementDto);

        assertThat(result.getBalance()).isEqualByComparingTo(new BigDecimal("2600.00"));
    }

    @Test
    @DisplayName("Should throw InsufficientBalanceException when balance is not enough")
    void registerMovement_InsufficientBalance_ThrowsException() {
        account.setCurrentBalance(new BigDecimal("100.00"));

        MovementDto movementDto = new MovementDto();
        movementDto.setAccountNumber("478758");
        movementDto.setValue(new BigDecimal("-575.00")); // More than available
        movementDto.setMovementType("WITHDRAWAL");

        when(accountRepository.findByAccountNumber("478758")).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> movementService.registerMovement(movementDto))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessageContaining("Balance not available");

        verify(accountRepository, never()).save(any());
        verify(movementRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when account not found")
    void registerMovement_AccountNotFound_ThrowsException() {
        MovementDto movementDto = new MovementDto();
        movementDto.setAccountNumber("999999");
        movementDto.setValue(new BigDecimal("-100.00"));

        when(accountRepository.findByAccountNumber("999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> movementService.registerMovement(movementDto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Should throw exception when account is inactive")
    void registerMovement_InactiveAccount_ThrowsException() {
        account.setStatus(false);

        MovementDto movementDto = new MovementDto();
        movementDto.setAccountNumber("478758");
        movementDto.setValue(new BigDecimal("100.00"));

        when(accountRepository.findByAccountNumber("478758")).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> movementService.registerMovement(movementDto))
                .isInstanceOf(IllegalStateException.class);
    }
}
