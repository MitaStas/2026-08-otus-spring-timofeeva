package ru.otus.hw.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.dto.AuthorDto;
import ru.otus.hw.dto.BookCreateDto;
import ru.otus.hw.dto.BookDto;
import ru.otus.hw.dto.BookResponseDto;
import ru.otus.hw.dto.BookUpdateDto;
import ru.otus.hw.dto.GenreDto;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.models.Book;
import ru.otus.hw.repositories.BookGenreCustomRepository;
import ru.otus.hw.repositories.BookRepository;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class BookServiceImpl implements BookService {

    private final AuthorService authorService;

    private final GenreService genreService;

    private final BookRepository bookRepository;

    private final BookGenreCustomRepository bookGenreCustomRepository;

    @Override
    public Mono<BookResponseDto> findById(long id) {
        return bookRepository.findById(id)
                .switchIfEmpty(Mono.error(new EntityNotFoundException("Сущность не найдена по ид %s".formatted(id))))
                .flatMap(this::toResponseDto);
    }

    @Override
    public Flux<BookResponseDto> findAll() {
        return bookRepository.findAll()
                .collectList()
                .flatMapMany(this::toResponseDtos);
    }

    @Override
    @Transactional
    public Mono<BookResponseDto> insert(BookCreateDto bookDto) {
        var book = new Book();
        return save(bookDto, book);
    }

    @Override
    @Transactional
    public Mono<BookResponseDto> update(BookUpdateDto bookUpdateDto) {
        return bookRepository
                .findById(bookUpdateDto.getId())
                .switchIfEmpty(Mono.error(() ->
                        new EntityNotFoundException("Book with id %s not found"
                                .formatted(bookUpdateDto.getId()))))
                .flatMap(book -> save(bookUpdateDto, book));
    }

    private Mono<BookResponseDto> save(BookDto bookDto, Book book) {
        long authorId = bookDto.getAuthorId();
        Set<Long> genresIds = new HashSet<>(bookDto.getGenreIds());
        Mono<AuthorDto> author = authorService.findById(authorId);
        Mono<List<GenreDto>> genres = genreService.findAllById(genresIds)
                .collectList()
                .flatMap(foundGenres -> {
                    if (foundGenres.size() != genresIds.size()) {
                        return Mono.error(new EntityNotFoundException(
                                "One or all genres with ids %s not found".formatted(genresIds)
                        ));
                    }
                    return Mono.just(foundGenres);
                });
        return Mono.zip(author, genres)
                .flatMap(values -> {
                    book.setTitle(bookDto.getTitle());
                    book.setAuthorId(authorId);
                    return bookRepository.save(book)
                            .flatMap(savedBook -> bookGenreCustomRepository.replaceGenres(savedBook.getId(), genresIds)
                                    .thenReturn(toResponseDto(savedBook, values.getT1(), values.getT2())));
                });
    }

    @Override
    public Mono<Void> deleteById(long id) {
        return bookRepository.deleteById(id);
    }

    private Mono<BookResponseDto> toResponseDto(Book book) {
        Mono<AuthorDto> author = authorService.findById(book.getAuthorId());
        Mono<List<GenreDto>> genres = genreService.findAllByBookId(book.getId())
                .collectList();
        return Mono.zip(author, genres)
                .map(values -> toResponseDto(book, values.getT1(), values.getT2()));
    }

    private Flux<BookResponseDto> toResponseDtos(List<Book> books) {
        if (books.isEmpty()) {
            return Flux.empty();
        }
        Set<Long> authorIds = books.stream().map(Book::getAuthorId).collect(Collectors.toSet());
        Set<Long> bookIds = books.stream().map(Book::getId).collect(Collectors.toSet());
        Mono<Map<Long, AuthorDto>> authorsById = authorService.findAllById(authorIds)
                .collectMap(AuthorDto::getId, x -> x);
        Mono<Map<Long, List<GenreDto>>> genresByBookId = bookGenreCustomRepository.findAllByBookIds(bookIds)
                .collectMultimap(BookGenreCustomRepository.BookGenreRow::bookId,
                        row -> GenreDto.fromDomainObject(row.genre()))
                .map(this::toGenreLists);
        return Mono.zip(authorsById, genresByBookId)
                .flatMapMany(values -> Flux.fromIterable(books)
                        .map(book -> toResponseDto(book,
                                requiredAuthor(values.getT1(), book.getAuthorId()),
                                values.getT2().getOrDefault(book.getId(), List.of()))));
    }

    private Map<Long, List<GenreDto>> toGenreLists(Map<Long, Collection<GenreDto>> genresByBookId) {
        return genresByBookId.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> List.copyOf(entry.getValue())));
    }

    private AuthorDto requiredAuthor(Map<Long, AuthorDto> authorsById, long authorId) {
        AuthorDto author = authorsById.get(authorId);
        if (author == null) {
            throw new EntityNotFoundException("Author with id %d not found".formatted(authorId));
        }
        return author;
    }

    private BookResponseDto toResponseDto(Book book, AuthorDto author, List<GenreDto> genres) {
        return new BookResponseDto(book.getId(), book.getTitle(), author, genres, List.of());
    }
}
