package ru.otus.hw.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookResponseDto {

    private long id;

    private String title;

    private AuthorDto author;

    private List<GenreDto> genres = List.of();

    private List<CommentDto> comments = List.of();
}
