package ru.otus.hw.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import ru.otus.hw.dto.AuthorDto;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Author;
import ru.otus.hw.repositories.AuthorRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class AuthorServiceTest {

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private AuthorServiceImpl authorService;

    @Test
    void shouldFindAuthors() {
        when(authorRepository.findById(1L)).thenReturn(Mono.just(new Author(1L, "Author one")));
        when(authorRepository.findAll()).thenReturn(Flux.just(new Author(1L, "First"), new Author(2L, "Second")));
        StepVerifier.create(authorService.findById(1L))
                .assertNext(author -> assertThat(author.getFullName()).isEqualTo("Author one"))
                .verifyComplete();
        StepVerifier.create(authorService.findAll().map(AuthorDto::getFullName))
                .expectNext("First", "Second")
                .verifyComplete();
    }

    @Test
    void shouldSignalNotFoundAuthor() {
        when(authorRepository.findById(42L)).thenReturn(Mono.empty());
        StepVerifier.create(authorService.findById(42L))
                .expectError(EntityNotFoundException.class)
                .verify();
    }

    @Test
    void shouldInsertUpdateAndDeleteAuthor() {
        Author author = new Author(1L, "Old name");
        when(authorRepository.save(new Author(0L, "Author one"))).thenReturn(Mono.just(new Author(1L, "Author one")));
        when(authorRepository.findById(1L)).thenReturn(Mono.just(author));
        when(authorRepository.save(author)).thenReturn(Mono.just(author));
        when(authorRepository.deleteById(1L)).thenReturn(Mono.empty());
        StepVerifier.create(authorService.insert("Author one"))
                .assertNext(dto -> assertThat(dto.getId()).isEqualTo(1L))
                .verifyComplete();
        StepVerifier.create(authorService.update(1L, "New name"))
                .assertNext(dto -> assertThat(dto.getFullName()).isEqualTo("New name"))
                .verifyComplete();
        StepVerifier.create(authorService.deleteById(1L)).verifyComplete();
        ArgumentCaptor<Author> captor = ArgumentCaptor.forClass(Author.class);
        verify(authorRepository, times(2)).save(captor.capture());
        assertThat(captor.getAllValues().get(0).getFullName()).isEqualTo("Author one");
    }
}
