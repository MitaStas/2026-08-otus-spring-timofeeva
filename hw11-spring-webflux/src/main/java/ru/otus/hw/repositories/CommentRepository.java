package ru.otus.hw.repositories;

import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.models.Comment;

public interface CommentRepository extends ReactiveCrudRepository<Comment, Long> {

    Mono<Comment> findById(long id);

    Mono<Comment> findByIdAndBookId(long id, long bookId);

    @Modifying
    @Query("delete from comments where id = :commentId and book_id = :bookId")
    Mono<Integer> deleteByIdAndBookId(long commentId, long bookId);

    Flux<Comment> findByBookId(long bookId);
}
