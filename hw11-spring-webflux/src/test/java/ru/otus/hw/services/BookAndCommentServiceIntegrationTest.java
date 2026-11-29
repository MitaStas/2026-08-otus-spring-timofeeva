package ru.otus.hw.services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import ru.otus.hw.dto.BookCreateDto;
import ru.otus.hw.dto.CommentDto;
import ru.otus.hw.exceptions.EntityNotFoundException;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class BookAndCommentServiceIntegrationTest {

    @Autowired
    private BookService bookService;

    @Autowired
    private CommentService commentService;

    @Test
    void shouldAssembleBookResponseFromReactiveRepositories() {
        StepVerifier.create(bookService.findById(1L))
                .assertNext(book -> {
                    assertThat(book.getAuthor().getFullName()).isEqualTo("Михаил Булгаков");
                    assertThat(book.getGenres()).hasSize(3);
                })
                .verifyComplete();
    }

    @Test
    void shouldDeleteBookAndCascadeToComments() {
        Mono<CommentDto> deletedComment = bookService.insert(new BookCreateDto(
                        "Book for cascade test", 1L, Set.of(1L)))
                .flatMap(book -> commentService.addComment(book.getId(), Mono.just(new CommentDto(0L, "Comment")))
                        .flatMap(comment -> bookService.deleteById(book.getId()).thenReturn(comment)));

        StepVerifier.create(deletedComment.flatMap(comment -> commentService.findById(comment.getId())))
                .expectError(EntityNotFoundException.class)
                .verify();
    }
}
