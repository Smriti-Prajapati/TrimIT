package com.trimit.app.controller;

import com.trimit.app.exception.BadRequestException;
import com.trimit.app.service.RedirectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/r")
@Tag(name = "Redirect")
public class RedirectController {

    private final RedirectService redirectService;

    public RedirectController(RedirectService redirectService) {
        this.redirectService = redirectService;
    }

    @GetMapping("/{shortCode}")
    @Operation(summary = "Redirect to original URL")
    public ResponseEntity<Void> redirect(
        @PathVariable String shortCode,
        HttpServletRequest request
    ) {
        try {
            String destination = redirectService.resolveDestination(shortCode, request);
            return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, destination)
                .build();
        } catch (BadRequestException ex) {
            if ("expired".equals(ex.getMessage())) {
                return ResponseEntity.status(HttpStatus.GONE)
                    .header("X-TrimIT-Status", "expired")
                    .build();
            }
            if ("disabled".equals(ex.getMessage())) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .header("X-TrimIT-Status", "disabled")
                    .build();
            }
            throw ex;
        }
    }
}
