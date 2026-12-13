package com.library.book_service.service;

import com.library.book_service.domain.Category;
import com.library.book_service.dto.CategoryRequest;
import com.library.book_service.dto.CategoryResponse;
import com.library.book_service.exception.BusinessRuleException;
import com.library.book_service.exception.NotFoundException;
import com.library.book_service.repository.BookRepository;
import com.library.book_service.repository.CategoryRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categories;
    private final BookRepository books;

    public CategoryService(CategoryRepository categories, BookRepository books) {
        this.categories = categories;
        this.books = books;
    }

    public List<CategoryResponse> findAll() {
        return categories.findAll().stream().map(CategoryResponse::from).toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest req) {
        String name = req.name().trim();
        if (categories.existsByNameIgnoreCase(name)) {
            throw new BusinessRuleException("Category '" + name + "' already exists");
        }
        return CategoryResponse.from(categories.save(new Category(name)));
    }

    /** Business rule: a category that still has books cannot be deleted. */
    @Transactional
    public void delete(Long id) {
        Category c = categories.findById(id)
                .orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
        if (books.existsByCategoryId(id)) {
            throw new BusinessRuleException("Category '" + c.getName() + "' still has books");
        }
        categories.delete(c);
    }
}
