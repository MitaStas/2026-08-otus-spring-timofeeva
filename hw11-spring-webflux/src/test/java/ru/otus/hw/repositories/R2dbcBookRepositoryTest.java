package ru.otus.hw.repositories;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class R2dbcBookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Test
    void shouldReadBookColumnsReactively() {
        StepVerifier.create(bookRepository.findById(1L))
                .assertNext(book -> {
                    assertThat(book.getTitle()).isEqualTo("Мастер и Маргарита");
                    assertThat(book.getAuthorId()).isEqualTo(1L);
                })
                .verifyComplete();
        StepVerifier.create(bookRepository.findAll())
                .expectNextCount(6)
                .verifyComplete();
    }
}
