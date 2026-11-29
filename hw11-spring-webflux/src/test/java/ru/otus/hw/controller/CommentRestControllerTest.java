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
import ru.otus.hw.controller.rest.CommentRestController;
import ru.otus.hw.dto.CommentDto;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.services.CommentService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebFluxTest(CommentRestController.class)
@Import(GlobalExceptionHandler.class)
class CommentRestControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CommentService commentService;

    @Test
    void shouldReturnCommentsByBookId() {
        CommentDto comment1 = new CommentDto(1L, "First comment");
        CommentDto comment2 = new CommentDto(2L, "Second comment");
        when(commentService.findByBookId(1L)).thenReturn(Flux.fromIterable(List.of(comment1, comment2)));
        webTestClient.get().uri("/api/books/{bookId}/comments", 1)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").isEqualTo(comment1.getId())
                .jsonPath("$[0].text").isEqualTo(comment1.getText())
                .jsonPath("$[1].id").isEqualTo(comment2.getId())
                .jsonPath("$[1].text").isEqualTo(comment2.getText());
    }

    @Test
    void shouldCreateComment() throws Exception {
        CommentDto request = new CommentDto(0L, "Comment");
        when(commentService.addComment(eq(1L), any())).thenAnswer(invocation -> invocation
                .<Mono<CommentDto>>getArgument(1)
                .map(dto -> new CommentDto(1L, dto.getText())));
        webTestClient.post().uri("/api/books/{bookId}/comments", 1)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(objectMapper.writeValueAsString(request))
                .exchange()
                .expectStatus().isCreated()
                .expectBody().jsonPath("$.text").isEqualTo("Comment");

        verify(commentService).addComment(eq(1L), any());
    }

    @Test
    void shouldDeleteComment() {
        when(commentService.deleteByBookIdAndId(1L, 2L)).thenReturn(Mono.empty());
        webTestClient.delete().uri("/api/books/{bookId}/comments/{commentId}", 1, 2)
                .exchange()
                .expectStatus().isNoContent();

        verify(commentService).deleteByBookIdAndId(1L, 2L);
    }

    @Test
    void shouldReturnNotFoundWhenCommentDoesNotBelongToBook() {
        when(commentService.deleteByBookIdAndId(1L, 2L))
                .thenReturn(Mono.error(new EntityNotFoundException("Comment not found")));

        webTestClient.delete().uri("/api/books/{bookId}/comments/{commentId}", 1, 2)
                .exchange()
                .expectStatus().isNotFound();
    }
}
