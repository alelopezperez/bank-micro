package com.bank.accountservice.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountStatementDto {

    @JsonProperty("Date")
    private LocalDate date;

    @JsonProperty("Client")
    private String client;

    @JsonProperty("Account Number")
    private String accountNumber;

    @JsonProperty("Type")
    private String type;

    @JsonProperty("Initial Balance")
    private BigDecimal initialBalance;

    @JsonProperty("Status")
    private Boolean status;

    @JsonProperty("Movement")
    private BigDecimal movement;

    @JsonProperty("Available Balance")
    private BigDecimal availableBalance;
}
