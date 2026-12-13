package com.library.book_service.service;

import com.library.book_service.domain.Book;
import com.library.book_service.domain.Category;
import com.library.book_service.domain.enums.BookCopyStatus;
import com.library.book_service.dto.BookRequest;
import com.library.book_service.dto.BookResponse;
import com.library.book_service.exception.BusinessRuleException;
import com.library.book_service.exception.NotFoundException;
import com.library.book_service.repository.BookCopyRepository;
import com.library.book_service.repository.BookRepository;
import com.library.book_service.repository.CategoryRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Every public method is @Transactional (class-level read-only, writes override it) because
 * Book.category is LAZY: we must build the response DTO while the session is still open.
 */
@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository books;
    private final CategoryRepository categories;
    private final BookCopyRepository copies;

    public BookService(BookRepository books, CategoryRepository categories, BookCopyRepository copies) {
        this.books = books;
        this.categories = categories;
        this.copies = copies;
    }

    public List<BookResponse> search(String title, String author, Long categoryId) {
        return books.search(blankIfNull(title), blankIfNull(author), categoryId)
                .stream().map(this::toResponse).toList();
    }

    public BookResponse get(Long id) {
        return toResponse(find(id));
    }

    @Transactional
    public BookResponse create(BookRequest req) {
        String isbn = req.isbn().trim();
        if (books.existsByIsbn(isbn)) {                       // OCL: Book.isbn is unique
            throw new BusinessRuleException("A book with ISBN " + isbn + " already exists");
        }
        Book book = new Book(req.title().trim(), req.author().trim(), isbn, findCategory(req.categoryId()));
        return toResponse(books.save(book));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest req) {
        Book book = find(id);
        String isbn = req.isbn().trim();
        if (books.existsByIsbnAndIdNot(isbn, id)) {
            throw new BusinessRuleException("A book with ISBN " + isbn + " already exists");
        }
        book.setTitle(req.title().trim());
        book.setAuthor(req.author().trim());
        book.setIsbn(isbn);
        book.setCategory(findCategory(req.categoryId()));
        return toResponse(book);
    }

    /** Business rule: a book cannot be deleted while one of its copies is out on loan. */
    @Transactional
    public void delete(Long id) {
        Book book = find(id);
        if (copies.existsByBookIdAndStatus(id, BookCopyStatus.BORROWED)) {
            throw new BusinessRuleException("Book " + id + " has borrowed copies and cannot be deleted");
        }
        copies.deleteByBookId(id);
        books.delete(book);
    }

    private Book find(Long id) {
        return books.findById(id).orElseThrow(() -> new NotFoundException("Book " + id + " not found"));
    }

    private Category findCategory(Long id) {
        return categories.findById(id).orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
    }

    private static String blankIfNull(String s) {
        return s == null ? "" : s.trim();
    }

    private BookResponse toResponse(Book b) {
        return BookResponse.from(b, copies.countByBookId(b.getId()),
                copies.countByBookIdAndStatus(b.getId(), BookCopyStatus.AVAILABLE));
    }
}
