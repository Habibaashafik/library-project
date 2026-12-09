package com.library.fines_service.controller;

import com.library.fines_service.dto.FineResponse;
import com.library.fines_service.service.FineService;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Private service-to-service endpoint. Loan Service calls this after return confirmation. */
@RestController
@RequestMapping("/internal/fines")
public class InternalFineController {
    private final FineService service;
    private final byte[] expectedKey;

    public InternalFineController(FineService service,
            @Value("${security.internal.api-key}") String apiKey) {
        this.service = service;
        this.expectedKey = apiKey.getBytes(StandardCharsets.UTF_8);
    }

    @PostMapping("/loans/{loanId}/calculate")
    public FineResponse calculate(@PathVariable Long loanId,
            @RequestHeader(name = "X-Internal-Service-Key", required = false) String suppliedKey) {
        if (suppliedKey == null || !MessageDigest.isEqual(expectedKey, suppliedKey.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid internal service key");
        }
        return service.generateForReturnedLoan(loanId);
    }
}
