package ru.otus.hw.repositories;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;
import ru.otus.hw.models.Comment;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class R2dbcCommentRepositoryTest {

    @Autowired
    private CommentRepository commentRepository;

    @Test
    void shouldReadCommentsReactively() {
        StepVerifier.create(commentRepository.findById(1L))
                .assertNext(comment -> {
                    assertThat(comment.getText()).isEqualTo("Любимый роман Булгакова");
                    assertThat(comment.getBookId()).isEqualTo(1L);
                })
                .verifyComplete();
        StepVerifier.create(commentRepository.findByBookId(1L))
                .expectNextCount(2)
                .verifyComplete();
        StepVerifier.create(commentRepository.findByIdAndBookId(1L, 1L))
                .expectNextCount(1)
                .verifyComplete();
        StepVerifier.create(commentRepository.findByIdAndBookId(1L, 2L))
                .verifyComplete();
    }

    @Test
    void shouldDeleteOnlyCommentBelongingToBook() {
        Comment newComment = new Comment().setText("Delete test").setBookId(1L);
        StepVerifier.create(commentRepository.save(newComment).flatMap(saved ->
                commentRepository.deleteByIdAndBookId(saved.getId(), 2L)
                        .flatMap(wrongBookCount -> commentRepository.findById(saved.getId())
                                .flatMap(found -> commentRepository.deleteByIdAndBookId(found.getId(), 1L)
                                        .flatMap(deletedCount -> commentRepository.deleteByIdAndBookId(found.getId(), 1L)
                                                .map(missingCount -> java.util.List.of(
                                                        wrongBookCount, deletedCount, missingCount)))))))
                .expectNext(java.util.List.of(0, 1, 0))
                .verifyComplete();
    }
}
