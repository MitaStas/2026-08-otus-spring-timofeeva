package ru.otus.hw.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class BookPageIntegrationTest {

    @Autowired
    private WebTestClient client;

    @Test
    void shouldRenderErrorPageForMissingBookAndKeepApiJson() {
        client.get().uri("/books?id=99999").exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_HTML)
                .expectBody(String.class).value(org.hamcrest.Matchers.containsString("Сущность не найдена"));
        client.get().uri("/api/books/99999").exchange()
                .expectStatus().isNotFound()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody().jsonPath("$.error").isEqualTo("Сущность не найдена по ид 99999");
        client.get().uri("/books").exchange().expectStatus().isOk();
        client.get().uri("/books?id=1").exchange().expectStatus().isOk();
    }
}
