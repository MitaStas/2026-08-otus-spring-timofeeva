package ru.otus.hw.repositories;

import lombok.RequiredArgsConstructor;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.otus.hw.models.Genre;

import java.util.Collection;
import java.util.Set;


@Repository
@RequiredArgsConstructor
public class BookGenreCustomRepository {

    private final DatabaseClient databaseClient;

    public Mono<Void> replaceGenres(long bookId, Set<Long> genreIds) {
        return deleteByBookId(bookId)
                .then(insertAll(bookId, genreIds));
    }

    public Mono<Void> deleteByBookId(long bookId) {
        return databaseClient.sql("""
                        delete from books_genres
                        where book_id = :bookId
                        """)
                .bind("bookId", bookId)
                .fetch()
                .rowsUpdated()
                .then();
    }

    public Mono<Void> insertAll(long bookId, Set<Long> genreIds) {
        return Flux.fromIterable(genreIds)
                .concatMap(genreId -> databaseClient.sql("""
                                insert into books_genres (book_id, genre_id)
                                values (:bookId, :genreId)
                                """)
                        .bind("bookId", bookId)
                        .bind("genreId", genreId)
                        .fetch()
                        .rowsUpdated())
                .then();
    }

    public Flux<BookGenreRow> findAllByBookIds(Collection<Long> bookIds) {
        if (bookIds.isEmpty()) {
            return Flux.empty();
        }
        return databaseClient.sql("""
                        select bg.book_id, g.id as genre_id, g.name as genre_name
                        from books_genres bg
                        join genres g on g.id = bg.genre_id
                        where bg.book_id in (:bookIds)
                        """)
                .bind("bookIds", bookIds)
                .map((row, metadata) -> new BookGenreRow(
                        row.get("book_id", Long.class),
                        new Genre(row.get("genre_id", Long.class), row.get("genre_name", String.class))))
                .all();
    }

    public record BookGenreRow(long bookId,
                               Genre genre) {
    }
}
