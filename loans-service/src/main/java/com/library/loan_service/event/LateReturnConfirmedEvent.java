package com.library.loan_service.event;

/** Published when a librarian confirms the return of a loan that was returned late. */
public record LateReturnConfirmedEvent(Long loanId) {
}
