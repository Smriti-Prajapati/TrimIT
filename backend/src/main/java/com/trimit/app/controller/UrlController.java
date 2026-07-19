package com.trimit.app.controller;

import com.trimit.app.dto.request.CreateUrlRequest;
import com.trimit.app.dto.request.UpdateUrlRequest;
import com.trimit.app.dto.response.PagedResponse;
import com.trimit.app.dto.response.UrlResponse;
import com.trimit.app.security.AuthenticatedUser;
import com.trimit.app.service.UrlService;
import com.trimit.app.util.QrCodeGenerator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/urls")
@Tag(name = "URLs")
public class UrlController {

    private final UrlService urlService;
    private final QrCodeGenerator qrCodeGenerator;
    private final String baseUrl;

    public UrlController(
        UrlService urlService,
        QrCodeGenerator qrCodeGenerator,
        @Value("${trimit.base-url}") String baseUrl
    ) {
        this.urlService = urlService;
        this.qrCodeGenerator = qrCodeGenerator;
        this.baseUrl = baseUrl;
    }

    @PostMapping
    @Operation(summary = "Create a short URL")
    public ResponseEntity<UrlResponse> create(
        @Valid @RequestBody CreateUrlRequest request,
        @AuthenticatedUser String userId
    ) {
        return ResponseEntity.status(201).body(urlService.create(request, userId));
    }

    @GetMapping
    @Operation(summary = "List all URLs for the authenticated user")
    public ResponseEntity<PagedResponse<UrlResponse>> list(
        @AuthenticatedUser String userId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "createdAt") String sort
    ) {
        return ResponseEntity.ok(urlService.listForUser(userId, page, size, sort));
    }

    @GetMapping("/search")
    @Operation(summary = "Search URLs")
    public ResponseEntity<PagedResponse<UrlResponse>> search(
        @AuthenticatedUser String userId,
        @RequestParam(required = false) String q,
        @RequestParam(required = false) String status,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(urlService.search(userId, q, status, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a specific URL by ID")
    public ResponseEntity<UrlResponse> getById(
        @PathVariable UUID id,
        @AuthenticatedUser String userId
    ) {
        return ResponseEntity.ok(urlService.getById(id, userId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a URL")
    public ResponseEntity<UrlResponse> update(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateUrlRequest request,
        @AuthenticatedUser String userId
    ) {
        return ResponseEntity.ok(urlService.update(id, request, userId));
    }

    @PatchMapping("/{id}/disable")
    @Operation(summary = "Disable a URL")
    public ResponseEntity<UrlResponse> disable(
        @PathVariable UUID id,
        @AuthenticatedUser String userId
    ) {
        return ResponseEntity.ok(urlService.disable(id, userId));
    }

    @PatchMapping("/{id}/enable")
    @Operation(summary = "Enable a URL")
    public ResponseEntity<UrlResponse> enable(
        @PathVariable UUID id,
        @AuthenticatedUser String userId
    ) {
        return ResponseEntity.ok(urlService.enable(id, userId));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a URL")
    public ResponseEntity<Void> delete(
        @PathVariable UUID id,
        @AuthenticatedUser String userId
    ) {
        urlService.delete(id, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/qr")
    @Operation(summary = "Download QR code for a URL")
    public ResponseEntity<byte[]> qrCode(
        @PathVariable UUID id,
        @AuthenticatedUser String userId,
        @RequestParam(defaultValue = "300") int size
    ) {
        var url = urlService.getById(id, userId);
        byte[] qr = qrCodeGenerator.generate(baseUrl + "/r/" + url.shortCode(), size);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"qr-" + url.shortCode() + ".png\"")
            .contentType(MediaType.IMAGE_PNG)
            .body(qr);
    }
}
