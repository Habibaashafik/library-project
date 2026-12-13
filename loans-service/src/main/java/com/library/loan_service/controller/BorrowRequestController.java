package com.library.loan_service.controller;

import com.library.loan_service.dto.BorrowRequestResponse;
import com.library.loan_service.dto.CreateBorrowRequest;
import com.library.loan_service.dto.LoanResponse;
import com.library.loan_service.security.CurrentUser;
import com.library.loan_service.security.Role;
import com.library.loan_service.service.BorrowRequestService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans/borrow-requests")
public class BorrowRequestController {

    private final BorrowRequestService service;

    public BorrowRequestController(BorrowRequestService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BorrowRequestResponse submit(CurrentUser user, @Valid @RequestBody CreateBorrowRequest body) {
        user.requireRole(Role.MEMBER);
        return service.submit(user.id(), body.bookCopyId());
    }

    @PostMapping("/{id}/cancel")
    public BorrowRequestResponse cancel(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.MEMBER);
        return service.cancel(user.id(), id);
    }

    @GetMapping("/my")
    public List<BorrowRequestResponse> mine(CurrentUser user) {
        user.requireRole(Role.MEMBER);
        return service.mine(user.id());
    }

    @GetMapping("/pending")
    public List<BorrowRequestResponse> pending(CurrentUser user) {
        user.requireRole(Role.LIBRARIAN);
        return service.pending();
    }

    @PostMapping("/{id}/approve")
    public LoanResponse approve(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.LIBRARIAN);
        return service.approve(user.id(), id);
    }

    @PostMapping("/{id}/reject")
    public BorrowRequestResponse reject(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.LIBRARIAN);
        return service.reject(user.id(), id);
    }
}
