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
import ru.otus.hw.controller.rest.GenreRestController;
import ru.otus.hw.dto.GenreDto;
import ru.otus.hw.services.GenreService;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebFluxTest(GenreRestController.class)
@Import(GlobalExceptionHandler.class)
class GenreRestControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GenreService genreService;

    @Test
    void shouldReturnAllGenres() throws JsonProcessingException {
        when(genreService.findAll()).thenReturn(Flux.just(genre()));
        webTestClient.get().uri("/api/genres")
                .exchange()
                .expectStatus().isOk()
                .expectBody().json(asJson(List.of(genre())));
    }

    @Test
    void shouldReturnGenreById() throws JsonProcessingException {
        when(genreService.findById(1L)).thenReturn(Mono.just(genre()));
        webTestClient.get().uri("/api/genres/{id}", 1)
                .exchange()
                .expectStatus().isOk()
                .expectBody().json(asJson(genre()));
    }

    @Test
    void shouldCreateGenre() throws JsonProcessingException {
        when(genreService.insert(any())).thenAnswer(invocation -> withId(invocation.getArgument(0), 1L));
        webTestClient.post().uri("/api/genres")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new GenreDto(0L, "Genre"))
                .exchange()
                .expectStatus().isCreated()
                .expectBody().json(asJson(genre()));
    }

    @Test
    void shouldReturnValidationErrorWhenGenreNameIsBlank() throws JsonProcessingException {
        when(genreService.insert(any())).thenAnswer(invocation -> withId(invocation.getArgument(0), 1L));
        webTestClient.post().uri("/api/genres")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new GenreDto(0L, ""))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().json(asJson(Map.of("name", "Не должно быть пустым")));
    }

    @Test
    void shouldUpdateGenre() throws JsonProcessingException {
        when(genreService.update(any())).thenAnswer(invocation -> invocation.<Mono<GenreDto>>getArgument(0)
                .map(dto -> new GenreDto(dto.getId(), "New Genre")));
        webTestClient.put().uri("/api/genres/{id}", 1)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new GenreDto(0L, "New Genre"))
                .exchange()
                .expectStatus().isOk()
                .expectBody().json(asJson(new GenreDto(1L, "New Genre")));
    }

    @Test
    void shouldDeleteGenre() {
        when(genreService.deleteById(1L)).thenReturn(Mono.empty());
        webTestClient.delete().uri("/api/genres/{id}", 1)
                .exchange()
                .expectStatus().isNoContent();

        verify(genreService).deleteById(1L);
    }

    @Test
    void shouldReturnConflictWhenGenreCannotBeDeleted() throws JsonProcessingException {
        when(genreService.deleteById(1L))
                .thenReturn(Mono.error(new DataIntegrityViolationException("In use")));
        webTestClient.delete().uri("/api/genres/{id}", 1)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody().json(asJson(Map.of("error",
                        "Невозможно удалить сущность: она используется в одной или нескольких книгах")));
    }

    private Mono<GenreDto> withId(Mono<GenreDto> genreDto, long id) {
        return genreDto.map(dto -> new GenreDto(id, dto.getName()));
    }

    private GenreDto genre() {
        return new GenreDto(1L, "Genre");
    }

    private String asJson(Object value) throws JsonProcessingException {
        return objectMapper.writeValueAsString(value);
    }
}
