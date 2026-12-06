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
import ru.otus.hw.dto.BookCreateDto;
import ru.otus.hw.dto.BookUpdateDto;
import ru.otus.hw.dto.GenreDto;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Book;
import ru.otus.hw.models.Genre;
import ru.otus.hw.repositories.BookGenreCustomRepository;
import ru.otus.hw.repositories.BookRepository;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private AuthorService authorService;

    @Mock
    private GenreService genreService;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookGenreCustomRepository bookGenreCustomRepository;

    @InjectMocks
    private BookServiceImpl bookService;

    @Test
    void shouldFindBookById() {
        Book book = book(1L, "Book", 1L);
        when(bookRepository.findById(1L)).thenReturn(Mono.just(book));
        when(authorService.findById(1L)).thenReturn(Mono.just(author(1L)));
        when(genreService.findAllByBookId(1L)).thenReturn(Flux.just(genreDto(1L)));

        StepVerifier.create(bookService.findById(1L))
                .assertNext(dto -> {
                    assertThat(dto.getTitle()).isEqualTo("Book");
                    assertThat(dto.getAuthor().getFullName()).isEqualTo("Author 1");
                    assertThat(dto.getGenres()).extracting("name").containsExactly("Genre 1");
                })
                .verifyComplete();
    }

    @Test
    void shouldLoadBookListWithoutPerBookQueries() {
        Book first = book(1L, "First", 1L);
        Book second = book(2L, "Second", 2L);
        when(bookRepository.findAll()).thenReturn(Flux.just(first, second));
        when(authorService.findAllById(Set.of(1L, 2L))).thenReturn(Flux.just(author(1L), author(2L)));
        when(bookGenreCustomRepository.findAllByBookIds(any())).thenReturn(Flux.just(
                new BookGenreCustomRepository.BookGenreRow(1L, genre(1L)),
                new BookGenreCustomRepository.BookGenreRow(2L, genre(2L))));

        StepVerifier.create(bookService.findAll())
                .assertNext(dto -> assertThat(dto.getGenres()).hasSize(1))
                .assertNext(dto -> assertThat(dto.getAuthor().getId()).isEqualTo(2L))
                .verifyComplete();

        verify(authorService, never()).findById(anyLong());
        verify(genreService, never()).findAllByBookId(anyLong());
        verify(authorService).findAllById(Set.of(1L, 2L));
        verify(bookGenreCustomRepository).findAllByBookIds(Set.of(1L, 2L));
    }

    @Test
    void shouldInsertBookAndSaveGenreLinks() {
        BookCreateDto request = new BookCreateDto("New book", 1L, Set.of(2L, 3L));
        when(authorService.findById(1L)).thenReturn(Mono.just(author(1L)));
        when(genreService.findAllById(Set.of(2L, 3L)))
                .thenReturn(Flux.just(genreDto(2L), genreDto(3L)));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> {
            Book saved = invocation.getArgument(0);
            saved.setId(7L);
            return Mono.just(saved);
        });
        when(bookGenreCustomRepository.replaceGenres(7L, Set.of(2L, 3L))).thenReturn(Mono.empty());

        StepVerifier.create(bookService.insert(request))
                .assertNext(dto -> {
                    assertThat(dto.getId()).isEqualTo(7L);
                    assertThat(dto.getGenres()).hasSize(2);
                })
                .verifyComplete();

        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(captor.capture());
        assertThat(captor.getValue().getAuthorId()).isEqualTo(1L);
        verify(bookGenreCustomRepository).replaceGenres(7L, Set.of(2L, 3L));
    }

    @Test
    void shouldRejectMissingBookAndAuthor() {
        when(bookRepository.findById(42L)).thenReturn(Mono.empty());
        when(authorService.findById(7L)).thenReturn(Mono.error(new EntityNotFoundException("Author not found")));
        when(genreService.findAllById(Set.of(1L)))
                .thenReturn(Flux.just(genreDto(1L)));

        StepVerifier.create(bookService.update(new BookUpdateDto(42L, "Book", 1L, Set.of(1L))))
                .expectError(EntityNotFoundException.class)
                .verify();
        StepVerifier.create(bookService.insert(new BookCreateDto("Book", 7L, Set.of(1L))))
                .expectError(EntityNotFoundException.class)
                .verify();
        verify(bookRepository, never()).save(any());
    }

    private AuthorDto author(long id) {
        return new AuthorDto(id, "Author " + id);
    }

    private GenreDto genreDto(long id) {
        return new GenreDto(id, "Genre " + id);
    }

    private Genre genre(long id) {
        return new Genre(id, "Genre " + id);
    }

    private Book book(long id, String title, long authorId) {
        Book book = new Book();
        book.setId(id);
        book.setTitle(title);
        book.setAuthorId(authorId);
        return book;
    }

}
