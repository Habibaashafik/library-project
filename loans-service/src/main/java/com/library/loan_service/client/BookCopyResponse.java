package com.library.loan_service.client;

/** Shape Loan Service expects from Book Service. status: AVAILABLE | BORROWED. */
public record BookCopyResponse(Long id, Long bookId, String status) {

    public boolean isAvailable() {
        return "AVAILABLE".equalsIgnoreCase(status);
    }
}
