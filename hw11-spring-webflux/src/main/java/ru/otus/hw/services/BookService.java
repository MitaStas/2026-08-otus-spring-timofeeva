package ru.otus.hw.services;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.dto.BookCreateDto;
import ru.otus.hw.dto.BookResponseDto;
import ru.otus.hw.dto.BookUpdateDto;

public interface BookService {
    Mono<BookResponseDto> findById(long id);

    Flux<BookResponseDto> findAll();

    Mono<BookResponseDto> insert(BookCreateDto book);

    Mono<BookResponseDto> update(BookUpdateDto book);

    Mono<Void> deleteById(long id);
}
