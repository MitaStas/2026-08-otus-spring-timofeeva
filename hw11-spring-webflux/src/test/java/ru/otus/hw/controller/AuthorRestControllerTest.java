package ru.otus.hw.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.controller.rest.AuthorRestController;
import ru.otus.hw.dto.AuthorDto;
import ru.otus.hw.services.AuthorService;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebFluxTest(AuthorRestController.class)
@Import(GlobalExceptionHandler.class)
class AuthorRestControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthorService authorService;

    @Test
    void shouldReturnAllAuthors() throws JsonProcessingException {
        when(authorService.findAll()).thenReturn(Flux.just(author()));
        webTestClient.get().uri("/api/authors")
                .exchange()
                .expectStatus().isOk()
                .expectBody().json(asJson(List.of(new AuthorDto(1L, "Author"))));
    }

    @Test
    void shouldReturnAuthorById() throws JsonProcessingException {
        when(authorService.findById(1L)).thenReturn(Mono.just(author()));
        webTestClient.get().uri("/api/authors/{id}", 1)
                .exchange()
                .expectStatus().isOk()
                .expectBody().json(asJson(author()));
    }

    @Test
    void shouldCreateAuthor() throws JsonProcessingException {
        when(authorService.insert("Author")).thenReturn(Mono.just(author()));
        webTestClient.post().uri("/api/authors")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new AuthorDto(0L, "Author"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody().json(asJson(author()));

        verify(authorService).insert("Author");
    }

    @Test
    void shouldReturnValidationErrorWhenAuthorNameIsBlank() throws JsonProcessingException {
        webTestClient.post().uri("/api/authors")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new AuthorDto(0L, ""))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().json(asJson(Map.of("fullName", "Не должно быть пустым")));
    }

    @Test
    void shouldUpdateAuthor() throws JsonProcessingException {
        AuthorDto updated = new AuthorDto(1L, "New Author");
        when(authorService.update(1L, "New Author")).thenReturn(Mono.just(updated));
        webTestClient.put().uri("/api/authors/{id}", 1)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new AuthorDto(0L, "New Author"))
                .exchange()
                .expectStatus().isOk()
                .expectBody().json(asJson(updated));

        verify(authorService).update(1L, "New Author");
    }

    @Test
    void shouldDeleteAuthor() {
        when(authorService.deleteById(1L)).thenReturn(Mono.empty());
        webTestClient.delete().uri("/api/authors/{id}", 1)
                .exchange()
                .expectStatus().isNoContent();

        verify(authorService).deleteById(1L);
    }

    @Test
    void shouldReturnConflictWhenAuthorCannotBeDeleted() throws JsonProcessingException {
        when(authorService.deleteById(1L))
                .thenReturn(Mono.error(new DataIntegrityViolationException("In use")));
        webTestClient.delete().uri("/api/authors/{id}", 1)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody().json(asJson(Map.of("error",
                        "Невозможно удалить сущность: она используется в одной или нескольких книгах")));
    }

    private AuthorDto author() {
        return new AuthorDto(1L, "Author");
    }

    private String asJson(Object value) throws JsonProcessingException {
        return objectMapper.writeValueAsString(value);
    }
}
