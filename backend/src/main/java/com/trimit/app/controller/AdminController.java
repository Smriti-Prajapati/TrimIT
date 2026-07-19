package com.trimit.app.controller;

import com.trimit.app.dto.response.PagedResponse;
import com.trimit.app.dto.response.UrlResponse;
import com.trimit.app.dto.response.UserResponse;
import com.trimit.app.exception.ResourceNotFoundException;
import com.trimit.app.mapper.UrlMapper;
import com.trimit.app.mapper.UserMapper;
import com.trimit.app.repository.ShortUrlRepository;
import com.trimit.app.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin")
public class AdminController {

    private final UserRepository userRepository;
    private final ShortUrlRepository urlRepository;
    private final UserMapper userMapper;
    private final UrlMapper urlMapper;

    public AdminController(
        UserRepository userRepository,
        ShortUrlRepository urlRepository,
        UserMapper userMapper,
        UrlMapper urlMapper
    ) {
        this.userRepository = userRepository;
        this.urlRepository = urlRepository;
        this.userMapper = userMapper;
        this.urlMapper = urlMapper;
    }

    @GetMapping("/users")
    @Operation(summary = "List all users")
    public ResponseEntity<PagedResponse<UserResponse>> listUsers(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(PagedResponse.from(
            userRepository.findAll(pageable).map(userMapper::toResponse)
        ));
    }

    @GetMapping("/users/{id}")
    @Operation(summary = "Get a specific user")
    public ResponseEntity<UserResponse> getUser(@PathVariable UUID id) {
        return ResponseEntity.ok(
            userRepository.findById(id).map(userMapper::toResponse)
                .orElseThrow(() -> ResourceNotFoundException.forUser(id.toString()))
        );
    }

    @PatchMapping("/users/{id}/deactivate")
    @Operation(summary = "Deactivate a user account")
    public ResponseEntity<UserResponse> deactivateUser(@PathVariable UUID id) {
        var user = userRepository.findById(id)
            .orElseThrow(() -> ResourceNotFoundException.forUser(id.toString()));
        user.setActive(false);
        return ResponseEntity.ok(userMapper.toResponse(userRepository.save(user)));
    }

    @PatchMapping("/users/{id}/activate")
    @Operation(summary = "Activate a user account")
    public ResponseEntity<UserResponse> activateUser(@PathVariable UUID id) {
        var user = userRepository.findById(id)
            .orElseThrow(() -> ResourceNotFoundException.forUser(id.toString()));
        user.setActive(true);
        return ResponseEntity.ok(userMapper.toResponse(userRepository.save(user)));
    }

    @GetMapping("/urls")
    @Operation(summary = "List all URLs across the platform")
    public ResponseEntity<PagedResponse<UrlResponse>> listUrls(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(PagedResponse.from(
            urlRepository.findAll(pageable).map(urlMapper::toResponse)
        ));
    }
}
