package com.bank.accountservice.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovementDto {

    private Long id;

    private LocalDate date;

    @NotBlank(message = "Movement type is required")
    private String movementType;

    @NotNull(message = "Value is required")
    private BigDecimal value;

    private BigDecimal balance;

    @NotNull(message = "Account number is required")
    private String accountNumber;
}
