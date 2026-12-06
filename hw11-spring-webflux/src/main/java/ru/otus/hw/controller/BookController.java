package ru.otus.hw.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;
import ru.otus.hw.services.BookService;

@Controller
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping("/")
    public String listPage() {
        return "listBooks";
    }

    @GetMapping("/books")
    public Mono<String> editPage(@RequestParam(required = false) Long id) {
        return id == null ? Mono.just("editBook") : bookService.findById(id).thenReturn("editBook");
    }

}
