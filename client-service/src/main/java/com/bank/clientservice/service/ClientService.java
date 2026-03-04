package com.bank.clientservice.service;

import com.bank.clientservice.model.dto.ClientDto;

import java.util.List;

public interface ClientService {

    ClientDto createClient(ClientDto clientDto);

    List<ClientDto> getAllClients();

    ClientDto getClientById(Long id);

    ClientDto getClientByClientId(String clientId);

    ClientDto updateClient(Long id, ClientDto clientDto);

    ClientDto partialUpdateClient(Long id, ClientDto clientDto);

    void deleteClient(Long id);
}
