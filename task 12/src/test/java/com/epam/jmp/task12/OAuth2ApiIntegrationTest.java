package com.epam.jmp.task12;

import com.epam.jmp.task12.book.BookRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class OAuth2ApiIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private MeterRegistry meterRegistry;

    @BeforeEach
    void clearBooks() {
        bookRepository.deleteAll();
    }

    @Test
    void clientCredentialsTokenCanCreateAndReadBook() {
        String token = token("books-write-client", "local-write-secret", "books.read books.write");
        HttpHeaders headers = bearerHeaders(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        String book = """
                {
                  "title": "Clean Code",
                  "author": "Robert C. Martin",
                  "isbn": "9780132350884",
                  "publishedOn": "2008-08-01",
                  "price": 42.50
                }
                """;

        ResponseEntity<Map> created = restTemplate.postForEntity(
                "/api/books", new HttpEntity<>(book, headers), Map.class);

        assertThat(created.getStatusCode().value()).isEqualTo(201);
        assertThat(created.getBody()).containsEntry("title", "Clean Code");

        ResponseEntity<Map[]> listed = restTemplate.exchange(
                "/api/books", HttpMethod.GET, new HttpEntity<>(bearerHeaders(token)), Map[].class);

        assertThat(listed.getStatusCode().value()).isEqualTo(200);
        assertThat(listed.getBody()).hasSize(1);

        Long id = ((Number) created.getBody().get("id")).longValue();
        String updatedBook = """
                {
                  "title": "Clean Code, Updated Edition",
                  "author": "Robert C. Martin",
                  "isbn": "9780132350885",
                  "publishedOn": "2008-08-01",
                  "price": 45.00
                }
                """;
        ResponseEntity<Map> updated = restTemplate.exchange(
                "/api/books/" + id,
                HttpMethod.PUT,
                new HttpEntity<>(updatedBook, headers),
                Map.class);
        assertThat(updated.getStatusCode().value()).isEqualTo(200);
        assertThat(updated.getBody()).containsEntry("title", "Clean Code, Updated Edition");

        ResponseEntity<Void> deleted = restTemplate.exchange(
                "/api/books/" + id, HttpMethod.DELETE, new HttpEntity<>(bearerHeaders(token)), Void.class);
        assertThat(deleted.getStatusCode().value()).isEqualTo(204);
    }

    @Test
    void readOnlyClientCannotCreateBook() {
        String token = token("books-read-client", "local-read-secret", "books.read");
        HttpHeaders headers = bearerHeaders(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/books",
                new HttpEntity<>("{\"title\":\"Denied\"}", headers),
                String.class);

        assertThat(response.getStatusCode().value()).isEqualTo(403);
    }

    @Test
    void apiRejectsRequestsWithoutBearerToken() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/books", String.class);

        assertThat(response.getStatusCode().value()).isEqualTo(401);
    }

    @Test
    void actuatorExposesHealthAndPrometheusMetrics() {
        String token = token("books-write-client", "local-write-secret", "books.read books.write");
        HttpHeaders headers = bearerHeaders(token);
        headers.setContentType(MediaType.APPLICATION_JSON);
        String book = """
                {
                  "title": "Observability",
                  "author": "Example Author",
                  "isbn": "9780000000001",
                  "publishedOn": "2024-01-01",
                  "price": 10.00
                }
                """;
        ResponseEntity<Map> created = restTemplate.postForEntity(
                "/api/books", new HttpEntity<>(book, headers), Map.class);
        assertThat(created.getStatusCode().value()).isEqualTo(201);

        ResponseEntity<Map> health = restTemplate.getForEntity("/actuator/health", Map.class);
        ResponseEntity<String> metrics = restTemplate.getForEntity("/actuator/prometheus", String.class);

        assertThat(health.getStatusCode().value()).isEqualTo(200);
        assertThat(health.getBody()).containsEntry("status", "UP");
        assertThat(metrics.getStatusCode().value()).isEqualTo(200);
        assertThat(metrics.getBody()).contains("jvm_info");
        assertThat(meterRegistry.find("books.created").counter().count()).isEqualTo(1);
    }

    private String token(String clientId, String secret, String scopes) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(clientId, secret);
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("scope", scopes);
        ResponseEntity<Map> response = restTemplate.postForEntity(
                "/oauth2/token", new HttpEntity<>(form, headers), Map.class);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        return (String) response.getBody().get("access_token");
    }

    private HttpHeaders bearerHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }
}
