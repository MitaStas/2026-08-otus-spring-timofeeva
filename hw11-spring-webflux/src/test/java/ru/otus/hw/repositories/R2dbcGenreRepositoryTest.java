package ru.otus.hw.repositories;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class R2dbcGenreRepositoryTest {

    @Autowired
    private GenreRepository genreRepository;

    @Test
    void shouldReadGenresAndBookGenreLinksReactively() {
        StepVerifier.create(genreRepository.findAllById(Set.of(1L, 3L)))
                .expectNextCount(2)
                .verifyComplete();
        StepVerifier.create(genreRepository.findAllByBookId(1L))
                .assertNext(genre -> assertThat(genre.getName()).isEqualTo("Классика"))
                .expectNextCount(2)
                .verifyComplete();
    }
}
