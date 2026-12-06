package ru.otus.hw.services;

import ru.otus.hw.dto.CommentDto;

import java.util.List;

public interface CommentService {
    CommentDto findById(long id);

    List<CommentDto> findAll();

    List<CommentDto> findByBookId(long bookId);

    CommentDto addComment(long bookId, String commentText);

    CommentDto update(long id, String text);

    void deleteByIdAndBookId(long id, long bookId);
}
