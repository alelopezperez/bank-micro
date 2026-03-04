package com.bank.accountservice.controller;

import com.bank.accountservice.model.dto.AccountStatementDto;
import com.bank.accountservice.model.dto.MovementDto;
import com.bank.accountservice.service.MovementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class MovementController {

    private final MovementService movementService;

    @PostMapping("/api/movimientos")
    public ResponseEntity<MovementDto> registerMovement(@Valid @RequestBody MovementDto movementDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movementService.registerMovement(movementDto));
    }

    @GetMapping("/api/movimientos")
    public ResponseEntity<List<MovementDto>> getAllMovements() {
        return ResponseEntity.ok(movementService.getAllMovements());
    }

    @GetMapping("/api/movimientos/{id}")
    public ResponseEntity<MovementDto> getMovementById(@PathVariable Long id) {
        return ResponseEntity.ok(movementService.getMovementById(id));
    }

    @PutMapping("/api/movimientos/{id}")
    public ResponseEntity<MovementDto> updateMovement(
            @PathVariable Long id,
            @RequestBody MovementDto movementDto) {
        return ResponseEntity.ok(movementService.updateMovement(id, movementDto));
    }

    @GetMapping("/api/movimientos/cuenta/{accountNumber}")
    public ResponseEntity<List<MovementDto>> getMovementsByAccount(@PathVariable String accountNumber) {
        return ResponseEntity.ok(movementService.getMovementsByAccount(accountNumber));
    }

    /**
     * F4: Account Statement Report
     * GET /api/reportes?fecha=startDate,endDate&cliente=clientId
     */
    @GetMapping("/api/reportes")
    public ResponseEntity<List<AccountStatementDto>> getAccountStatement(
            @RequestParam("fecha") String fecha,
            @RequestParam("cliente") String cliente) {

        // Parse date range: format "startDate,endDate" e.g. "2022-01-01,2022-12-31"
        String[] dates = fecha.split(",");
        LocalDate startDate = LocalDate.parse(dates[0].trim());
        LocalDate endDate = dates.length > 1 ? LocalDate.parse(dates[1].trim()) : LocalDate.now();

        return ResponseEntity.ok(movementService.getAccountStatement(startDate, endDate, cliente));
    }
}
