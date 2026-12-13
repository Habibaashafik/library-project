package com.library.fines_service.controller;

import com.library.fines_service.dto.FineResponse;
import com.library.fines_service.service.FineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fines")
@Tag(name = "Fines", description = "Fine retrieval endpoints")
public class FineController {
    private final FineService service;

    public FineController(FineService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Get all fines (Admin or Librarian)")
    public List<FineResponse> getAll() { return service.getAll(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Get a fine by its ID")
    public FineResponse getById(@PathVariable Long id) { return service.getById(id); }

    @GetMapping("/member/{memberId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN') or (hasRole('MEMBER') and authentication.tokenAttributes['memberId'] == #memberId)")
    @Operation(summary = "Get fines belonging to a member")
    public List<FineResponse> getByMember(@PathVariable Long memberId) {
        return service.getByMember(memberId);
    }

    @GetMapping("/unpaid")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Get all unpaid fines")
    public List<FineResponse> getUnpaid() { return service.getUnpaid(); }
}
