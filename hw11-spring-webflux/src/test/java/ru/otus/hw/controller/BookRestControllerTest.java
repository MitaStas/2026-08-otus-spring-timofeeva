package ru.otus.hw.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.controller.rest.BookRestController;
import ru.otus.hw.dto.AuthorDto;
import ru.otus.hw.dto.BookCreateDto;
import ru.otus.hw.dto.BookResponseDto;
import ru.otus.hw.dto.BookUpdateDto;
import ru.otus.hw.dto.GenreDto;
import ru.otus.hw.services.BookService;

import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebFluxTest(BookRestController.class)
@Import(GlobalExceptionHandler.class)
class BookRestControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BookService bookService;

    @Test
    void shouldReturnAllBooks() {
        BookResponseDto book = book();
        when(bookService.findAll()).thenReturn(Flux.just(book));

        webTestClient.get().uri("/api/books")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").isEqualTo(book.getId())
                .jsonPath("$[0].title").isEqualTo(book.getTitle());
    }

    @Test
    void shouldReturnBook() {
        when(bookService.findById(1L)).thenReturn(Mono.just(book()));
        webTestClient.get().uri("/api/books/{id}", 1)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.author.fullName").isEqualTo("Author")
                .jsonPath("$.genres[0].name").isEqualTo("Genre")
                .jsonPath("$.comments").isEmpty();
    }

    @Test
    void shouldCreateBook() throws Exception {
        BookCreateDto request = new BookCreateDto("Book", 2L, Set.of(3L));
        when(bookService.insert(request)).thenReturn(Mono.just(book()));
        webTestClient.post().uri("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(objectMapper.writeValueAsString(request))
                .exchange()
                .expectStatus().isCreated()
                .expectBody().jsonPath("$.id").isEqualTo(1);

        verify(bookService).insert(request);
    }

    @Test
    void shouldReturnValidationErrorsWhenCreatingBook() {
        webTestClient.post().uri("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"title":"Book","genreIds":[3]}
                        """)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.authorId").isEqualTo("Выберите автора");
    }

    @Test
    void shouldUpdateBook() throws Exception {
        BookUpdateDto request = new BookUpdateDto(100L, "Book", 2L, Set.of(3L));
        when(bookService.update(any())).thenReturn(Mono.just(book()));
        webTestClient.put().uri("/api/books/{id}", 1)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(objectMapper.writeValueAsString(request))
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.id").isEqualTo(1);

        verify(bookService).update(argThat(book -> book.getId() == 1L && book.getGenreIds().equals(Set.of(3L))));
    }

    @Test
    void shouldReturnValidationErrorsWhenUpdatingBook() {
        webTestClient.put().uri("/api/books/{id}", 1)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"title":"Book","genreIds":[3]}
                        """)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.authorId").isEqualTo("Выберите автора");
    }

    @Test
    void shouldReturnValidationErrorsWhenEmptyTitle() throws Exception {
        BookCreateDto request = new BookCreateDto("", 2L, Set.of(3L));
        webTestClient.post().uri("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(objectMapper.writeValueAsString(request))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.title").value(anyOf(
                        is("Не должно быть пустым"),
                        is("Длина наименования должна быть от 1 до 100")));
    }

    @Test
    void shouldDeleteBook() {
        when(bookService.deleteById(1L)).thenReturn(Mono.empty());
        webTestClient.delete().uri("/api/books/{id}", 1)
                .exchange()
                .expectStatus().isNoContent();

        verify(bookService).deleteById(1L);
    }

    private BookResponseDto book() {
        return new BookResponseDto(1L, "Book", new AuthorDto(2L, "Author"),
                List.of(new GenreDto(3L, "Genre")), List.of());
    }
}
