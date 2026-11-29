package ru.otus.hw.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.dto.AuthorDto;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Author;
import ru.otus.hw.repositories.AuthorRepository;

import java.util.Set;

@RequiredArgsConstructor
@Service
public class AuthorServiceImpl implements AuthorService {
    private final AuthorRepository authorRepository;

    @Override
    public Mono<AuthorDto> findById(long id) {
        return authorRepository.findById(id)
                .map(AuthorDto::fromDomainObject)
                .switchIfEmpty(Mono.error(new EntityNotFoundException(
                        "Author with id %d not found".formatted(id))));
    }

    @Override
    public Flux<AuthorDto> findAll() {
        return authorRepository
                .findAll()
                .map(AuthorDto::fromDomainObject);
    }

    @Override
    public Flux<AuthorDto> findAllById(Set<Long> ids) {
        return authorRepository
                .findAllById(ids)
                .map(AuthorDto::fromDomainObject);
    }

    @Override
    public Mono<AuthorDto> insert(String fullName) {
        return authorRepository
                .save(new Author(0, fullName))
                .map(AuthorDto::fromDomainObject);
    }

    @Override
    @Transactional
    public Mono<AuthorDto> update(long id, String fullName) {
        return authorRepository.findById(id)
                .switchIfEmpty(Mono.error(new EntityNotFoundException(
                        "Author with id %d not found".formatted(id))))
                .flatMap(author1 -> {
                    author1.setFullName(fullName);
                    return authorRepository.save(author1);
                })
                .map(AuthorDto::fromDomainObject);
    }

    @Override
    public Mono<Void> deleteById(long id) {
        return authorRepository.deleteById(id);
    }
}
