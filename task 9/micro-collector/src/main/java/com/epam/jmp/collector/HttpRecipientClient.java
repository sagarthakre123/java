package com.epam.jmp.collector;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;

@Component
public class HttpRecipientClient implements RecipientClient {
    private final RestClient restClient;

    public HttpRecipientClient(RestClient.Builder builder,
                               @Value("${app.recipient.base-url:http://localhost:8082}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    @Override
    public Optional<NotificationMessage> getNextMessage() {
        ResponseEntity<NotificationMessage> response = restClient.get()
                .uri("/message")
                .retrieve()
                .toEntity(NotificationMessage.class);
        return Optional.ofNullable(response.getBody());
    }
}
