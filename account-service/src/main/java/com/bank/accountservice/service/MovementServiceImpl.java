package com.bank.accountservice.service;

import com.bank.accountservice.exception.InsufficientBalanceException;
import com.bank.accountservice.exception.ResourceNotFoundException;
import com.bank.accountservice.messaging.ClientServiceClient;
import com.bank.accountservice.model.dto.AccountStatementDto;
import com.bank.accountservice.model.dto.ClientInfoDto;
import com.bank.accountservice.model.dto.MovementDto;
import com.bank.accountservice.model.entity.Account;
import com.bank.accountservice.model.entity.Movement;
import com.bank.accountservice.repository.AccountRepository;
import com.bank.accountservice.repository.MovementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MovementServiceImpl implements MovementService {

    private final MovementRepository movementRepository;
    private final AccountRepository accountRepository;
    private final ClientServiceClient clientServiceClient;

    @Override
    @Transactional
    public MovementDto registerMovement(MovementDto movementDto) {
        log.info("Registering movement for account: {}", movementDto.getAccountNumber());

        Account account = accountRepository.findByAccountNumber(movementDto.getAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + movementDto.getAccountNumber()));

        if (!account.getStatus()) {
            throw new IllegalStateException("Account is inactive: " + movementDto.getAccountNumber());
        }

        BigDecimal newBalance = account.getCurrentBalance().add(movementDto.getValue());

        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientBalanceException("Balance not available");
        }

        // Determine movement type based on value sign
        String movementType = movementDto.getValue().compareTo(BigDecimal.ZERO) >= 0 ? "DEPOSIT" : "WITHDRAWAL";
        if (movementDto.getMovementType() != null && !movementDto.getMovementType().isBlank()) {
            movementType = movementDto.getMovementType();
        }

        Movement movement = new Movement();
        movement.setDate(movementDto.getDate() != null ? movementDto.getDate() : LocalDate.now());
        movement.setMovementType(movementType);
        movement.setValue(movementDto.getValue());
        movement.setBalance(newBalance);
        movement.setAccount(account);

        // Update account balance
        account.setCurrentBalance(newBalance);
        accountRepository.save(account);

        Movement saved = movementRepository.save(movement);
        log.info("Movement registered with id: {}, new balance: {}", saved.getId(), newBalance);

        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovementDto> getAllMovements() {
        return movementRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MovementDto getMovementById(Long id) {
        Movement movement = movementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movement not found with id: " + id));
        return mapToDto(movement);
    }

    @Override
    @Transactional
    public MovementDto updateMovement(Long id, MovementDto movementDto) {
        Movement existing = movementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movement not found with id: " + id));

        existing.setMovementType(movementDto.getMovementType());
        existing.setDate(movementDto.getDate());

        return mapToDto(movementRepository.save(existing));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovementDto> getMovementsByAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
        return movementRepository.findByAccountId(account.getId()).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountStatementDto> getAccountStatement(LocalDate startDate, LocalDate endDate, String clientId) {
        log.info("Generating account statement for client: {} from {} to {}", clientId, startDate, endDate);

        // Get client info from client-service
        ClientInfoDto clientInfo = clientServiceClient.getClientInfo(clientId);
        String clientName = clientInfo != null ? clientInfo.getName() : clientId;

        List<Movement> movements = movementRepository.findByClientIdAndDateBetween(clientId, startDate, endDate);

        return movements.stream().map(movement -> {
            Account account = movement.getAccount();
            AccountStatementDto dto = new AccountStatementDto();
            dto.setDate(movement.getDate());
            dto.setClient(clientName);
            dto.setAccountNumber(account.getAccountNumber());
            dto.setType(account.getAccountType());
            dto.setInitialBalance(account.getInitialBalance());
            dto.setStatus(account.getStatus());
            dto.setMovement(movement.getValue());
            dto.setAvailableBalance(movement.getBalance());
            return dto;
        }).collect(Collectors.toList());
    }

    private MovementDto mapToDto(Movement movement) {
        MovementDto dto = new MovementDto();
        dto.setId(movement.getId());
        dto.setDate(movement.getDate());
        dto.setMovementType(movement.getMovementType());
        dto.setValue(movement.getValue());
        dto.setBalance(movement.getBalance());
        dto.setAccountNumber(movement.getAccount().getAccountNumber());
        return dto;
    }
}
