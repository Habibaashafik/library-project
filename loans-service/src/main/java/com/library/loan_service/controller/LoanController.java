package com.library.loan_service.controller;

import com.library.loan_service.domain.LoanStatus;
import com.library.loan_service.dto.LoanResponse;
import com.library.loan_service.security.CurrentUser;
import com.library.loan_service.security.Role;
import com.library.loan_service.service.LoanService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    /** Current loans and history. Optional ?status=ACTIVE|RETURN_REQUESTED|RETURNED */
    @GetMapping("/my")
    public List<LoanResponse> mine(CurrentUser user, @RequestParam(value = "status", required = false) LoanStatus status) {
        user.requireRole(Role.MEMBER);
        return service.myLoans(user.id(), status);
    }

    @GetMapping("/active")
    public List<LoanResponse> active(CurrentUser user) {
        user.requireRole(Role.LIBRARIAN);
        return service.activeLoans();
    }

    @GetMapping("/return-requests")
    public List<LoanResponse> returnRequests(CurrentUser user) {
        user.requireRole(Role.LIBRARIAN);
        return service.returnRequests();
    }

    @PostMapping("/{loanId}/return-request")
    public LoanResponse requestReturn(CurrentUser user, @PathVariable("loanId") Long loanId) {
        user.requireRole(Role.MEMBER);
        return service.requestReturn(user.id(), loanId);
    }

    @PostMapping("/{loanId}/confirm-return")
    public LoanResponse confirmReturn(CurrentUser user, @PathVariable("loanId") Long loanId) {
        user.requireRole(Role.LIBRARIAN);
        return service.confirmReturn(user.id(), loanId);
    }
}
