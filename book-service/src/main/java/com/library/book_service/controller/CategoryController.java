package com.library.book_service.controller;

import com.library.book_service.dto.CategoryRequest;
import com.library.book_service.dto.CategoryResponse;
import com.library.book_service.security.CurrentUser;
import com.library.book_service.security.Role;
import com.library.book_service.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books/categories")
@Tag(name = "Categories")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List all categories (any logged-in user). 200")
    public List<CategoryResponse> list(CurrentUser user) {
        return service.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a category (LIBRARIAN, ADMIN). 201 / 400 / 403 / 409 duplicate name")
    public CategoryResponse create(CurrentUser user, @Valid @RequestBody CategoryRequest body) {
        user.requireRole(Role.LIBRARIAN, Role.ADMIN);
        return service.create(body);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a category (ADMIN). 204 / 403 / 404 / 409 still has books")
    public void delete(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.ADMIN);
        service.delete(id);
    }
}
