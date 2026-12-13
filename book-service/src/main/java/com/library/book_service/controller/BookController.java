package com.library.book_service.controller;

import com.library.book_service.dto.BookRequest;
import com.library.book_service.dto.BookResponse;
import com.library.book_service.dto.CopyResponse;
import com.library.book_service.security.CurrentUser;
import com.library.book_service.security.Role;
import com.library.book_service.service.BookCopyService;
import com.library.book_service.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Books")
public class BookController {

    private final BookService books;
    private final BookCopyService copies;

    public BookController(BookService books, BookCopyService copies) {
        this.books = books;
        this.copies = copies;
    }

    @GetMapping
    @Operation(summary = "Search the catalog by title / author / categoryId (any logged-in user). 200")
    public List<BookResponse> search(CurrentUser user,
                                     @RequestParam(name = "title", required = false) String title,
                                     @RequestParam(name = "author", required = false) String author,
                                     @RequestParam(name = "categoryId", required = false) Long categoryId) {
        return books.search(title, author, categoryId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one book with copy counts. 200 / 404")
    public BookResponse get(CurrentUser user, @PathVariable("id") Long id) {
        return books.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a book (LIBRARIAN, ADMIN). 201 / 400 / 403 / 404 category / 409 duplicate ISBN")
    public BookResponse create(CurrentUser user, @Valid @RequestBody BookRequest body) {
        user.requireRole(Role.LIBRARIAN, Role.ADMIN);
        return books.create(body);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a book (LIBRARIAN, ADMIN). 200 / 400 / 403 / 404 / 409 duplicate ISBN")
    public BookResponse update(CurrentUser user, @PathVariable("id") Long id, @Valid @RequestBody BookRequest body) {
        user.requireRole(Role.LIBRARIAN, Role.ADMIN);
        return books.update(id, body);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a book and its copies (ADMIN). 204 / 403 / 404 / 409 a copy is borrowed")
    public void delete(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.ADMIN);
        books.delete(id);
    }

    @GetMapping("/{bookId}/copies")
    @Operation(summary = "List the physical copies of a book. 200 / 404")
    public List<CopyResponse> copiesOf(CurrentUser user, @PathVariable("bookId") Long bookId) {
        return copies.listForBook(bookId);
    }

    @PostMapping("/{bookId}/copies")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add one physical copy, no body needed (LIBRARIAN, ADMIN). 201 / 403 / 404")
    public CopyResponse addCopy(CurrentUser user, @PathVariable("bookId") Long bookId) {
        user.requireRole(Role.LIBRARIAN, Role.ADMIN);
        return copies.addCopy(bookId);
    }
}
