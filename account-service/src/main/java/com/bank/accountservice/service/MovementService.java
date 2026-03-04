package com.bank.accountservice.service;

import com.bank.accountservice.model.dto.AccountStatementDto;
import com.bank.accountservice.model.dto.MovementDto;

import java.time.LocalDate;
import java.util.List;

public interface MovementService {

    MovementDto registerMovement(MovementDto movementDto);

    List<MovementDto> getAllMovements();

    MovementDto getMovementById(Long id);

    MovementDto updateMovement(Long id, MovementDto movementDto);

    List<MovementDto> getMovementsByAccount(String accountNumber);

    List<AccountStatementDto> getAccountStatement(LocalDate startDate, LocalDate endDate, String clientId);
}
