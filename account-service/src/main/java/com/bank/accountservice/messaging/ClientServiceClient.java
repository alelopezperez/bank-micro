package com.bank.accountservice.messaging;

import com.bank.accountservice.model.dto.ClientInfoDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClientServiceClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${client.service.url:http://client-service:8081}")
    private String clientServiceUrl;

    public ClientInfoDto getClientInfo(String clientId) {
        try {
            return webClientBuilder.build()
                    .get()
                    .uri(clientServiceUrl + "/api/clientes/clientId/{clientId}", clientId)
                    .retrieve()
                    .bodyToMono(ClientInfoDto.class)
                    .timeout(Duration.ofSeconds(5))
                    .onErrorResume(e -> {
                        log.warn("Could not fetch client info for clientId {}: {}", clientId, e.getMessage());
                        // Return a fallback with just the clientId
                        ClientInfoDto fallback = new ClientInfoDto();
                        fallback.setClientId(clientId);
                        fallback.setName(clientId);
                        fallback.setStatus(true);
                        return Mono.just(fallback);
                    })
                    .block();
        } catch (Exception e) {
            log.warn("Error calling client service: {}", e.getMessage());
            ClientInfoDto fallback = new ClientInfoDto();
            fallback.setClientId(clientId);
            fallback.setName(clientId);
            return fallback;
        }
    }
}
