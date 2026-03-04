package com.bank.accountservice;

import com.bank.accountservice.model.dto.AccountDto;
import com.bank.accountservice.model.dto.MovementDto;
import com.bank.accountservice.model.entity.Account;
import com.bank.accountservice.model.entity.Movement;
import com.bank.accountservice.repository.AccountRepository;
import com.bank.accountservice.repository.MovementRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * F6: Integration Test
 * Tests the full account + movement flow end-to-end.
 * Uses @ActiveProfiles("test") for an in-memory H2 database.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Account and Movement Integration Tests")
class AccountMovementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private MovementRepository movementRepository;

    private Account testAccount;

    @BeforeEach
    void setUp() {
        movementRepository.deleteAll();
        accountRepository.deleteAll();

        testAccount = new Account();
        testAccount.setAccountNumber("TEST001");
        testAccount.setAccountType("Savings");
        testAccount.setInitialBalance(new BigDecimal("1000.00"));
        testAccount.setCurrentBalance(new BigDecimal("1000.00"));
        testAccount.setStatus(true);
        testAccount.setClientId("CLIENT001");
        testAccount = accountRepository.save(testAccount);
    }

    @Test
    @DisplayName("Should create account via REST endpoint")
    void createAccount_Integration() throws Exception {
        AccountDto accountDto = new AccountDto();
        accountDto.setAccountNumber("INT001");
        accountDto.setAccountType("Checking");
        accountDto.setInitialBalance(new BigDecimal("500.00"));
        accountDto.setStatus(true);
        accountDto.setClientId("CLIENT002");

        mockMvc.perform(post("/api/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(accountDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("INT001"))
                .andExpect(jsonPath("$.currentBalance").value(500.00));
    }

    @Test
    @DisplayName("Should register deposit movement and update balance")
    void registerDeposit_Integration() throws Exception {
        MovementDto movementDto = new MovementDto();
        movementDto.setAccountNumber("TEST001");
        movementDto.setValue(new BigDecimal("250.00"));
        movementDto.setMovementType("DEPOSIT");
        movementDto.setDate(LocalDate.now());

        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(movementDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.value").value(250.00))
                .andExpect(jsonPath("$.balance").value(1250.00));
    }

    @Test
    @DisplayName("Should return 422 when insufficient balance")
    void registerWithdrawal_InsufficientBalance_Returns422() throws Exception {
        MovementDto movementDto = new MovementDto();
        movementDto.setAccountNumber("TEST001");
        movementDto.setValue(new BigDecimal("-9999.00")); // More than available
        movementDto.setMovementType("WITHDRAWAL");
        movementDto.setDate(LocalDate.now());

        mockMvc.perform(post("/api/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(movementDto)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value("Balance not available"));
    }

    @Test
    @DisplayName("Should retrieve all accounts")
    void getAllAccounts_Integration() throws Exception {
        mockMvc.perform(get("/api/cuentas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].accountNumber").value("TEST001"));
    }
}
