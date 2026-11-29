package ru.otus.hw.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.dto.CommentDto;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Comment;
import ru.otus.hw.repositories.BookRepository;
import ru.otus.hw.repositories.CommentRepository;

@RequiredArgsConstructor
@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;

    private final BookRepository bookRepository;

    @Override
    public Mono<CommentDto> findById(long id) {
        return commentRepository.findById(id)
                .map(CommentDto::fromDomainObject)
                .switchIfEmpty(Mono.error((new EntityNotFoundException("Сущность не найдена по ид %s".formatted(id)))));
    }

    @Override
    public Flux<CommentDto> findAll() {
        return commentRepository.findAll()
                .map(CommentDto::fromDomainObject);
    }

    @Override
    public Flux<CommentDto> findByBookId(long bookId) {
        return commentRepository.findByBookId(bookId)
                .map(CommentDto::fromDomainObject);
    }

    @Override
    @Transactional
    public Mono<CommentDto> addComment(long bookId, Mono<CommentDto> commentDtoMono) {
        return bookRepository.findById(bookId)
                .switchIfEmpty(Mono.error(new EntityNotFoundException("Book with id %d not found".formatted(bookId))))
                .then(commentDtoMono
                        .map(commentDto -> new Comment()
                                .setText(commentDto.getText())
                                .setBookId(bookId))
                        .flatMap(commentRepository::save)
                        .map(CommentDto::fromDomainObject));

    }

    @Override
    @Transactional
    public Mono<CommentDto> update(long id, String text) {
        return commentRepository.findById(id)
                .switchIfEmpty(Mono.error(new EntityNotFoundException("Comment with id %d not found".formatted(id))))
                .map(comment1 -> comment1.setText(text))
                .flatMap(commentRepository::save)
                .map(CommentDto::fromDomainObject);
    }

    @Override
    public Mono<Void> deleteByBookIdAndId(long bookId, long commentId) {
        return commentRepository.deleteByIdAndBookId(commentId, bookId)
                .flatMap(deleted -> deleted == 0
                        ? Mono.error(new EntityNotFoundException(
                                "Comment with id %d not found for book with id %d".formatted(commentId, bookId)))
                        : Mono.empty());
    }
}
