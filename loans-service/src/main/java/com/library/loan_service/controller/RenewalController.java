package com.library.loan_service.controller;

import com.library.loan_service.dto.RenewalRequestResponse;
import com.library.loan_service.security.CurrentUser;
import com.library.loan_service.security.Role;
import com.library.loan_service.service.RenewalService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
public class RenewalController {

    private final RenewalService service;

    public RenewalController(RenewalService service) {
        this.service = service;
    }

    @PostMapping("/{loanId}/renewal-requests")
    @ResponseStatus(HttpStatus.CREATED)
    public RenewalRequestResponse submit(CurrentUser user, @PathVariable("loanId") Long loanId) {
        user.requireRole(Role.MEMBER);
        return service.submit(user.id(), loanId);
    }

    @GetMapping("/renewal-requests/my")
    public List<RenewalRequestResponse> mine(CurrentUser user) {
        user.requireRole(Role.MEMBER);
        return service.mine(user.id());
    }

    @GetMapping("/renewal-requests/pending")
    public List<RenewalRequestResponse> pending(CurrentUser user) {
        user.requireRole(Role.LIBRARIAN);
        return service.pending();
    }

    @PostMapping("/renewal-requests/{id}/approve")
    public RenewalRequestResponse approve(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.LIBRARIAN);
        return service.approve(user.id(), id);
    }

    @PostMapping("/renewal-requests/{id}/reject")
    public RenewalRequestResponse reject(CurrentUser user, @PathVariable("id") Long id) {
        user.requireRole(Role.LIBRARIAN);
        return service.reject(user.id(), id);
    }
}
