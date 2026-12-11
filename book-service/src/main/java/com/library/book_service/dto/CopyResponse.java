package com.library.book_service.dto;

import com.library.book_service.domain.BookCopy;
import com.library.book_service.domain.enums.BookCopyStatus;

public record CopyResponse(Long id, Long bookId, BookCopyStatus status) {
    public static CopyResponse from(BookCopy c) {
        return new CopyResponse(c.getId(), c.getBook().getId(), c.getStatus());
    }
}
