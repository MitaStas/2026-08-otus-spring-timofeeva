package ru.otus.hw.services;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.dto.GenreDto;

import java.util.Set;

public interface GenreService {
    Mono<GenreDto> findById(long id);

    Flux<GenreDto> findAll();

    Flux<GenreDto> findAllById(Set<Long> genresIds);

    Flux<GenreDto> findAllByBookId(Long bookId);

    Mono<GenreDto> insert(Mono<GenreDto> genreDtoMono);

    Mono<GenreDto> update(Mono<GenreDto> genreDtoMono);

    Mono<Void> deleteById(long id);
}
