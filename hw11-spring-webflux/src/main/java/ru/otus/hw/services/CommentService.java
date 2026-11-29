package ru.otus.hw.services;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.dto.CommentDto;

public interface CommentService {
    Mono<CommentDto> findById(long id);

    Flux<CommentDto> findAll();

    Flux<CommentDto> findByBookId(long bookId);

    Mono<CommentDto> addComment(long bookId, Mono<CommentDto> commentText);

    Mono<CommentDto> update(long id, String text);

    Mono<Void> deleteByBookIdAndId(long bookId, long commentId);
}
