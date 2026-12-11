package com.library.book_service.controller;

import com.library.book_service.dto.CopyResponse;
import com.library.book_service.security.CurrentUser;
import com.library.book_service.security.Role;
import com.library.book_service.service.BookCopyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books/copies")
@Tag(name = "Copies (used by Loan Service)")
public class BookCopyController {

    private final BookCopyService service;

    public BookCopyController(BookCopyService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a copy and its status. 200 / 404")
    public CopyResponse get(CurrentUser user, @PathVariable("id") Long id) {
        return service.get(id);
    }

    @PostMapping("/{id}/borrow")
    @Operation(summary = "AVAILABLE -> BORROWED, atomic (LIBRARIAN, ADMIN). 200 / 403 / 404 / 409 not available")
    public CopyResponse borrow(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.LIBRARIAN, Role.ADMIN);
        return service.borrow(id);
    }

    @PostMapping("/{id}/return")
    @Operation(summary = "BORROWED -> AVAILABLE, idempotent (LIBRARIAN, ADMIN). 200 / 403 / 404")
    public CopyResponse giveBack(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.LIBRARIAN, Role.ADMIN);
        return service.giveBack(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove a copy (ADMIN). 204 / 403 / 404 / 409 copy is borrowed")
    public void remove(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.ADMIN);
        service.removeCopy(id);
    }
}
