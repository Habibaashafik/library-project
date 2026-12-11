package com.library.book_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.library.book_service.domain.Book;
import com.library.book_service.domain.BookCopy;
import com.library.book_service.domain.Category;
import com.library.book_service.domain.enums.BookCopyStatus;
import com.library.book_service.exception.BusinessRuleException;
import com.library.book_service.exception.NotFoundException;
import com.library.book_service.repository.BookCopyRepository;
import com.library.book_service.repository.BookRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookCopyServiceTest {

    @Mock BookCopyRepository copies;
    @Mock BookRepository books;
    @InjectMocks BookCopyService service;

    private BookCopy copy() {
        return new BookCopy(new Book("t", "a", "i", new Category("c")));
    }

    @Test
    void borrowSucceedsWhenAtomicUpdateChangesOneRow() {
        when(copies.changeStatus(1L, BookCopyStatus.AVAILABLE, BookCopyStatus.BORROWED)).thenReturn(1);
        when(copies.findById(1L)).thenReturn(Optional.of(copy()));
        assertThat(service.borrow(1L)).isNotNull();
    }

    @Test
    void borrowFailsWith409WhenNotAvailable() {
        when(copies.changeStatus(1L, BookCopyStatus.AVAILABLE, BookCopyStatus.BORROWED)).thenReturn(0);
        when(copies.findById(1L)).thenReturn(Optional.of(copy()));
        assertThatThrownBy(() -> service.borrow(1L)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void borrowFailsWith404WhenCopyMissing() {
        when(copies.changeStatus(9L, BookCopyStatus.AVAILABLE, BookCopyStatus.BORROWED)).thenReturn(0);
        when(copies.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.borrow(9L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void removeBorrowedCopyIsRejected() {
        BookCopy c = copy();
        c.setStatus(BookCopyStatus.BORROWED);
        when(copies.findById(2L)).thenReturn(Optional.of(c));
        assertThatThrownBy(() -> service.removeCopy(2L)).isInstanceOf(BusinessRuleException.class);
    }
}
