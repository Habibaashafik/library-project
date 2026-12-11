package com.library.book_service.service;

import static com.library.book_service.domain.enums.BookCopyStatus.AVAILABLE;
import static com.library.book_service.domain.enums.BookCopyStatus.BORROWED;

import com.library.book_service.domain.Book;
import com.library.book_service.domain.BookCopy;
import com.library.book_service.dto.CopyResponse;
import com.library.book_service.exception.BusinessRuleException;
import com.library.book_service.exception.NotFoundException;
import com.library.book_service.repository.BookCopyRepository;
import com.library.book_service.repository.BookRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BookCopyService {

    private final BookCopyRepository copies;
    private final BookRepository books;

    public BookCopyService(BookCopyRepository copies, BookRepository books) {
        this.copies = copies;
        this.books = books;
    }

    public List<CopyResponse> listForBook(Long bookId) {
        if (!books.existsById(bookId)) {
            throw new NotFoundException("Book " + bookId + " not found");
        }
        return copies.findByBookIdOrderById(bookId).stream().map(CopyResponse::from).toList();
    }

    public CopyResponse get(Long copyId) {
        return CopyResponse.from(find(copyId));
    }

    /** Adds one new physical copy; it starts as AVAILABLE. */
    @Transactional
    public CopyResponse addCopy(Long bookId) {
        Book book = books.findById(bookId)
                .orElseThrow(() -> new NotFoundException("Book " + bookId + " not found"));
        return CopyResponse.from(copies.save(new BookCopy(book)));
    }

    /** Business rule: a copy that is currently borrowed cannot be removed. */
    @Transactional
    public void removeCopy(Long copyId) {
        BookCopy copy = find(copyId);
        if (copy.getStatus() == BORROWED) {
            throw new BusinessRuleException("Copy " + copyId + " is borrowed and cannot be removed");
        }
        copies.delete(copy);
    }

    /**
     * Called by Loan Service when a librarian approves a borrow request.
     * AVAILABLE -> BORROWED in one atomic UPDATE: if two approvals race, only one gets 1 row changed.
     */
    @Transactional
    public CopyResponse borrow(Long copyId) {
        if (copies.changeStatus(copyId, AVAILABLE, BORROWED) == 0) {
            BookCopy copy = find(copyId);                                   // 404 if it does not exist
            throw new BusinessRuleException("Copy " + copy.getId()
                    + " is not available (status " + copy.getStatus() + ")"); // 409
        }
        return CopyResponse.from(find(copyId));
    }

    /**
     * Called by Loan Service when a librarian confirms a return. BORROWED -> AVAILABLE.
     * Idempotent: if the copy is already AVAILABLE nothing changes and we still answer 200,
     * so Loan Service can safely retry.
     */
    @Transactional
    public CopyResponse giveBack(Long copyId) {
        copies.changeStatus(copyId, BORROWED, AVAILABLE);
        return CopyResponse.from(find(copyId));                             // 404 if missing
    }

    private BookCopy find(Long id) {
        return copies.findById(id).orElseThrow(() -> new NotFoundException("Book copy " + id + " not found"));
    }
}
