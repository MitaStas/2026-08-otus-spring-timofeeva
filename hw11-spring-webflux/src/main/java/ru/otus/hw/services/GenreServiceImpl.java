package ru.otus.hw.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.dto.GenreDto;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Genre;
import ru.otus.hw.repositories.GenreRepository;

import java.util.Set;

@RequiredArgsConstructor
@Service
public class GenreServiceImpl implements GenreService {
    private final GenreRepository genreRepository;

    @Override
    public Mono<GenreDto> findById(long id) {
        return genreRepository.findById(id)
                .map(GenreDto::fromDomainObject)
                .switchIfEmpty(Mono.error(new EntityNotFoundException("Сущность не найдена по ид %s".formatted(id))));
    }

    @Override
    public Flux<GenreDto> findAll() {
        return genreRepository.findAll()
                .map(GenreDto::fromDomainObject);
    }

    @Override
    public Flux<GenreDto> findAllById(Set<Long> genresIds) {
        return genreRepository.findAllById(genresIds)
                .map(GenreDto::fromDomainObject);
    }

    @Override
    public Flux<GenreDto> findAllByBookId(Long bookId) {
        return genreRepository.findAllByBookId(bookId)
                .map(GenreDto::fromDomainObject);
    }

    @Override
    public Mono<GenreDto> insert(Mono<GenreDto> genreDtoMono) {
        return genreDtoMono
                .flatMap(x -> {
                    var genre = new Genre(0, x.getName());
                    return genreRepository.save(genre);
                })
                .map(GenreDto::fromDomainObject);

    }

    @Override
    @Transactional
    public Mono<GenreDto> update(Mono<GenreDto> genreDtoMono) {
        return genreDtoMono
                .flatMap(genreDto -> genreRepository.findById(genreDto.getId()).map(
                        genreDB -> {
                            genreDB.setName(genreDto.getName());
                            return genreDB;
                        }))
                .switchIfEmpty(Mono.error(new EntityNotFoundException("Сущность не найдена")))
                .flatMap(genreRepository::save)
                .map(GenreDto::fromDomainObject);
    }

    @Override
    public Mono<Void> deleteById(long id) {
        return genreRepository.deleteById(id);
    }
}
