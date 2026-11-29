package ru.otus.hw.dto;

import java.util.Set;

public interface BookDto {
    String getTitle();

    Long getAuthorId();

    Set<Long> getGenreIds();

    void setTitle(String title);

    void setAuthorId(Long authorId);

    void setGenreIds(Set<Long> genreIds);

}
