package com.bank.clientservice;

import com.bank.clientservice.exception.BusinessException;
import com.bank.clientservice.exception.ResourceNotFoundException;
import com.bank.clientservice.model.dto.ClientDto;
import com.bank.clientservice.model.entity.Client;
import com.bank.clientservice.repository.ClientRepository;
import com.bank.clientservice.service.ClientServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Client Service Unit Tests")
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client client;
    private ClientDto clientDto;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setId(1L);
        client.setName("Jose Lema");
        client.setGender("Male");
        client.setAge(30);
        client.setIdentification("1234567890");
        client.setAddress("Otavalo sn y principal");
        client.setPhone("098254785");
        client.setClientId("JL001");
        client.setPassword("1234");
        client.setStatus(true);

        clientDto = new ClientDto();
        clientDto.setName("Jose Lema");
        clientDto.setGender("Male");
        clientDto.setAge(30);
        clientDto.setIdentification("1234567890");
        clientDto.setAddress("Otavalo sn y principal");
        clientDto.setPhone("098254785");
        clientDto.setClientId("JL001");
        clientDto.setPassword("1234");
        clientDto.setStatus(true);
    }

    @Test
    @DisplayName("Should create client successfully")
    void createClient_Success() {
        when(clientRepository.existsByClientId(anyString())).thenReturn(false);
        when(clientRepository.existsByIdentification(anyString())).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenReturn(client);

        ClientDto result = clientService.createClient(clientDto);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Jose Lema");
        assertThat(result.getClientId()).isEqualTo("JL001");
        assertThat(result.getStatus()).isTrue();
        verify(clientRepository, times(1)).save(any(Client.class));
    }

    @Test
    @DisplayName("Should throw BusinessException when clientId already exists")
    void createClient_DuplicateClientId_ThrowsException() {
        when(clientRepository.existsByClientId("JL001")).thenReturn(true);

        assertThatThrownBy(() -> clientService.createClient(clientDto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Client ID already exists");

        verify(clientRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should return all clients")
    void getAllClients_Success() {
        Client client2 = new Client();
        client2.setId(2L);
        client2.setName("Marianela Montalvo");
        client2.setClientId("MM001");

        when(clientRepository.findAll()).thenReturn(Arrays.asList(client, client2));

        List<ClientDto> result = clientService.getAllClients();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Jose Lema");
        assertThat(result.get(1).getName()).isEqualTo("Marianela Montalvo");
    }

    @Test
    @DisplayName("Should find client by id")
    void getClientById_Success() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));

        ClientDto result = clientService.getClientById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Jose Lema");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when client not found by id")
    void getClientById_NotFound_ThrowsException() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.getClientById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Client not found with id: 99");
    }

    @Test
    @DisplayName("Should update client successfully")
    void updateClient_Success() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.existsByClientId(anyString())).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenReturn(client);

        clientDto.setAddress("New Address");
        ClientDto result = clientService.updateClient(1L, clientDto);

        assertThat(result).isNotNull();
        verify(clientRepository, times(1)).save(any(Client.class));
    }

    @Test
    @DisplayName("Should delete client successfully")
    void deleteClient_Success() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        doNothing().when(clientRepository).delete(client);

        clientService.deleteClient(1L);

        verify(clientRepository, times(1)).delete(client);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existing client")
    void deleteClient_NotFound_ThrowsException() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.deleteClient(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Should partially update client")
    void partialUpdateClient_Success() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepository.save(any(Client.class))).thenReturn(client);

        ClientDto partialDto = new ClientDto();
        partialDto.setPhone("099999999");

        ClientDto result = clientService.partialUpdateClient(1L, partialDto);

        assertThat(result).isNotNull();
        verify(clientRepository, times(1)).save(any(Client.class));
    }
}
