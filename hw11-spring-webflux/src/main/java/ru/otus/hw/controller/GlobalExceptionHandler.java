package ru.otus.hw.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.reactive.resource.NoResourceFoundException;
import org.springframework.web.reactive.result.view.Rendering;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;
import ru.otus.hw.exceptions.EntityNotFoundException;
import ru.otus.hw.exceptions.NotFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice(assignableTypes = {BookController.class, AuthorController.class, GenreController.class})
public class GlobalExceptionHandler {

    @ExceptionHandler({NotFoundException.class, EntityNotFoundException.class})
    public Rendering handlePageNotFound(RuntimeException ex) {
        return Rendering.view("customError")
                .status(HttpStatus.NOT_FOUND)
                .modelAttribute("errorText", "Сущность не найдена")
                .build();
    }

    @Slf4j
    @RestControllerAdvice(basePackages = "ru.otus.hw.controller.rest")
    public static class RestExceptionHandler {

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<Map<String, String>>> handleValidationException(WebExchangeBindException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return Mono.just(ResponseEntity.badRequest().body(errors));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public Mono<ResponseEntity<Void>> handleNoResourceFoundException(NoResourceFoundException ex) {
        return Mono.just(ResponseEntity.notFound().build());
    }

    @ExceptionHandler(ServerWebInputException.class)
    public Mono<ResponseEntity<Map<String, String>>> handleInvalidRequest(ServerWebInputException ex) {
        return Mono.just(ResponseEntity.badRequest().body(Map.of("error", "Некорректный запрос")));
    }

    @ExceptionHandler({NotFoundException.class, EntityNotFoundException.class})
    public Mono<ResponseEntity<Map<String, String>>> handleNotFoundException(RuntimeException ex) {
        return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage())));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public Mono<ResponseEntity<Map<String, String>>> handleDataIntegrityViolationException
            (DataIntegrityViolationException ex) {
        String errorText = "Невозможно удалить сущность: она используется в одной или нескольких книгах";
        return Mono.just(ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", errorText)));
    }

    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<Map<String, String>>> handleUnexpectedException(Exception ex) {
        log.error("Unexpected error while processing request", ex);
        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Внутренняя ошибка сервера")));
    }

    }

}
