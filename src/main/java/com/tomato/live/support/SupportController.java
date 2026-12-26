
package com.tomato.live.support;

import com.tomato.live.support.dto.SupportRequest;
import com.tomato.live.support.dto.SupportResponse;
import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/support")
public class SupportController {

    private final SupportService supportService;

    public SupportController(
            SupportService supportService
    ) {
        this.supportService = supportService;
    }

    @PostMapping("/ask")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<SupportResponse> ask(
            Authentication authentication,
            @Valid @RequestBody SupportRequest request
    ) {

        return ResponseEntity.ok(
                supportService.ask(
                        authentication.getName(),
                        request
                )
        );
    }
}
