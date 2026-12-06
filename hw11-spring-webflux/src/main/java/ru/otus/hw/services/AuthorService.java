package ru.otus.hw.services;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.dto.AuthorDto;

import java.util.Set;

public interface AuthorService {
    Mono<AuthorDto> findById(long id);

    Flux<AuthorDto> findAll();

    Flux<AuthorDto> findAllById(Set<Long> ids);

    Mono<AuthorDto> insert(String fullName);

    Mono<AuthorDto> update(long id, String fullName);

    Mono<Void> deleteById(long id);
}
