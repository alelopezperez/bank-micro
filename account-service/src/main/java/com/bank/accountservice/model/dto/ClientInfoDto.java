package com.bank.accountservice.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientInfoDto {
    private String clientId;
    private String name;
    private Boolean status;
}
