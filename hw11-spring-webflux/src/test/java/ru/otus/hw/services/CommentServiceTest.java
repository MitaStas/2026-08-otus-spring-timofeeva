package ru.otus.hw.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import ru.otus.hw.dto.CommentDto;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Comment;
import ru.otus.hw.repositories.BookRepository;
import ru.otus.hw.repositories.CommentRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private CommentServiceImpl commentService;

    @Test
    void shouldFindComments() {
        Comment comment = comment(1L, "Text", 1L);
        when(commentRepository.findById(1L)).thenReturn(Mono.just(comment));
        when(commentRepository.findByBookId(1L)).thenReturn(Flux.just(comment));

        StepVerifier.create(commentService.findById(1L))
                .expectNext(new CommentDto(1L, "Text"))
                .verifyComplete();
        StepVerifier.create(commentService.findByBookId(1L))
                .expectNext(new CommentDto(1L, "Text"))
                .verifyComplete();
    }

    @Test
    void shouldAddCommentToExistingBook() {
        Book book = new Book();
        book.setId(1L);
        when(bookRepository.findById(1L)).thenReturn(Mono.just(book));
        when(commentRepository.save(any(Comment.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(commentService.addComment(1L, Mono.just(new CommentDto(0L, "New comment"))))
                .assertNext(dto -> assertThat(dto.getText()).isEqualTo("New comment"))
                .verifyComplete();

        ArgumentCaptor<Comment> captor = ArgumentCaptor.forClass(Comment.class);
        verify(commentRepository).save(captor.capture());
        assertThat(captor.getValue().getBookId()).isEqualTo(1L);
    }

    @Test
    void shouldRejectCommentForMissingBook() {
        when(bookRepository.findById(42L)).thenReturn(Mono.empty());

        StepVerifier.create(commentService.addComment(42L, Mono.just(new CommentDto(0L, "Text"))))
                .expectError(EntityNotFoundException.class)
                .verify();

        verify(commentRepository, never()).save(any());
    }

    @Test
    void shouldUpdateAndDeleteComment() {
        Comment comment = comment(1L, "Old", 1L);
        when(commentRepository.findById(1L)).thenReturn(Mono.just(comment));
        when(commentRepository.save(comment)).thenReturn(Mono.just(comment));
        when(commentRepository.deleteByIdAndBookId(1L, 1L)).thenReturn(Mono.just(1));

        StepVerifier.create(commentService.update(1L, "New"))
                .expectNext(new CommentDto(1L, "New"))
                .verifyComplete();
        StepVerifier.create(commentService.deleteByBookIdAndId(1L, 1L)).verifyComplete();
    }

    @Test
    void shouldRejectDeletingCommentOfAnotherBook() {
        when(commentRepository.deleteByIdAndBookId(2L, 1L)).thenReturn(Mono.just(0));

        StepVerifier.create(commentService.deleteByBookIdAndId(1L, 2L))
                .expectError(EntityNotFoundException.class)
                .verify();

        verify(commentRepository).deleteByIdAndBookId(2L, 1L);
    }

    private Comment comment(long id, String text, long bookId) {
        return new Comment().setId(id).setText(text).setBookId(bookId);
    }
}
