package ru.otus.hw.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import ru.otus.hw.dto.GenreDto;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Genre;
import ru.otus.hw.repositories.GenreRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GenreServiceTest {

    @Mock
    private GenreRepository genreRepository;

    @InjectMocks
    private GenreServiceImpl genreService;

    @Test
    void shouldFindGenres() {
        when(genreRepository.findById(1L)).thenReturn(Mono.just(new Genre(1L, "Fantasy")));
        when(genreRepository.findAll()).thenReturn(Flux.just(new Genre(1L, "Fantasy"), new Genre(2L, "Drama")));

        StepVerifier.create(genreService.findById(1L))
                .assertNext(dto -> assertThat(dto.getName()).isEqualTo("Fantasy"))
                .verifyComplete();
        StepVerifier.create(genreService.findAll().map(GenreDto::getName))
                .expectNext("Fantasy", "Drama")
                .verifyComplete();
    }

    @Test
    void shouldSignalMissingGenre() {
        when(genreRepository.findById(42L)).thenReturn(Mono.empty());

        StepVerifier.create(genreService.findById(42L))
                .expectError(EntityNotFoundException.class)
                .verify();
    }

    @Test
    void shouldInsertUpdateAndDeleteGenre() {
        Genre existing = new Genre(1L, "Fantasy");
        when(genreRepository.save(new Genre(0L, "Fantasy"))).thenReturn(Mono.just(existing));
        when(genreRepository.findById(1L)).thenReturn(Mono.just(existing));
        when(genreRepository.save(existing)).thenReturn(Mono.just(existing));
        when(genreRepository.deleteById(1L)).thenReturn(Mono.empty());

        StepVerifier.create(genreService.insert(Mono.just(new GenreDto(0L, "Fantasy"))))
                .expectNext(new GenreDto(1L, "Fantasy"))
                .verifyComplete();
        StepVerifier.create(genreService.update(Mono.just(new GenreDto(1L, "Science fiction"))))
                .assertNext(dto -> assertThat(dto.getName()).isEqualTo("Science fiction"))
                .verifyComplete();
        StepVerifier.create(genreService.deleteById(1L)).verifyComplete();

        verify(genreRepository).deleteById(1L);
    }
}
