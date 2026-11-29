package ru.otus.hw.repositories;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class R2dbcAuthorRepositoryTest {

    @Autowired
    private AuthorRepository authorRepository;

    @Test
    void shouldReadSeededAuthorsReactively() {
        StepVerifier.create(authorRepository.findById(1L))
                .assertNext(author -> assertThat(author.getFullName()).isEqualTo("Михаил Булгаков"))
                .verifyComplete();
        StepVerifier.create(authorRepository.findAll())
                .expectNextCount(5)
                .verifyComplete();
        StepVerifier.create(authorRepository.findById(100L))
                .verifyComplete();
    }
}
