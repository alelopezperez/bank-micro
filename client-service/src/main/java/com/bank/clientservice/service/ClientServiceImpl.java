package com.bank.clientservice.service;

import com.bank.clientservice.exception.BusinessException;
import com.bank.clientservice.exception.ResourceNotFoundException;
import com.bank.clientservice.model.dto.ClientDto;
import com.bank.clientservice.model.entity.Client;
import com.bank.clientservice.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;

    @Override
    @Transactional
    public ClientDto createClient(ClientDto clientDto) {
        log.info("Creating client with clientId: {}", clientDto.getClientId());

        if (clientRepository.existsByClientId(clientDto.getClientId())) {
            throw new BusinessException("Client ID already exists: " + clientDto.getClientId());
        }
        if (clientRepository.existsByIdentification(clientDto.getIdentification())) {
            throw new BusinessException("Identification already exists: " + clientDto.getIdentification());
        }

        Client client = mapToEntity(clientDto);
        Client saved = clientRepository.save(client);
        log.info("Client created with id: {}", saved.getId());
        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientDto> getAllClients() {
        return clientRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ClientDto getClientById(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));
        return mapToDto(client);
    }

    @Override
    @Transactional(readOnly = true)
    public ClientDto getClientByClientId(String clientId) {
        Client client = clientRepository.findByClientId(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with clientId: " + clientId));
        return mapToDto(client);
    }

    @Override
    @Transactional
    public ClientDto updateClient(Long id, ClientDto clientDto) {
        log.info("Updating client with id: {}", id);
        Client existing = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));

        // Check clientId uniqueness only if changed
        if (!existing.getClientId().equals(clientDto.getClientId())
                && clientRepository.existsByClientId(clientDto.getClientId())) {
            throw new BusinessException("Client ID already exists: " + clientDto.getClientId());
        }

        updateEntityFromDto(existing, clientDto);
        Client updated = clientRepository.save(existing);
        return mapToDto(updated);
    }

    @Override
    @Transactional
    public ClientDto partialUpdateClient(Long id, ClientDto clientDto) {
        log.info("Partially updating client with id: {}", id);
        Client existing = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));

        if (clientDto.getName() != null) existing.setName(clientDto.getName());
        if (clientDto.getGender() != null) existing.setGender(clientDto.getGender());
        if (clientDto.getAge() != null) existing.setAge(clientDto.getAge());
        if (clientDto.getAddress() != null) existing.setAddress(clientDto.getAddress());
        if (clientDto.getPhone() != null) existing.setPhone(clientDto.getPhone());
        if (clientDto.getPassword() != null) existing.setPassword(clientDto.getPassword());
        if (clientDto.getStatus() != null) existing.setStatus(clientDto.getStatus());

        Client updated = clientRepository.save(existing);
        return mapToDto(updated);
    }

    @Override
    @Transactional
    public void deleteClient(Long id) {
        log.info("Deleting client with id: {}", id);
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));
        clientRepository.delete(client);
        log.info("Client deleted with id: {}", id);
    }

    private Client mapToEntity(ClientDto dto) {
        Client client = new Client();
        client.setName(dto.getName());
        client.setGender(dto.getGender());
        client.setAge(dto.getAge());
        client.setIdentification(dto.getIdentification());
        client.setAddress(dto.getAddress());
        client.setPhone(dto.getPhone());
        client.setClientId(dto.getClientId());
        client.setPassword(dto.getPassword());
        client.setStatus(dto.getStatus());
        return client;
    }

    private void updateEntityFromDto(Client client, ClientDto dto) {
        client.setName(dto.getName());
        client.setGender(dto.getGender());
        client.setAge(dto.getAge());
        client.setIdentification(dto.getIdentification());
        client.setAddress(dto.getAddress());
        client.setPhone(dto.getPhone());
        client.setClientId(dto.getClientId());
        client.setPassword(dto.getPassword());
        client.setStatus(dto.getStatus());
    }

    private ClientDto mapToDto(Client client) {
        ClientDto dto = new ClientDto();
        dto.setId(client.getId());
        dto.setName(client.getName());
        dto.setGender(client.getGender());
        dto.setAge(client.getAge());
        dto.setIdentification(client.getIdentification());
        dto.setAddress(client.getAddress());
        dto.setPhone(client.getPhone());
        dto.setClientId(client.getClientId());
        dto.setPassword(client.getPassword());
        dto.setStatus(client.getStatus());
        return dto;
    }
}
