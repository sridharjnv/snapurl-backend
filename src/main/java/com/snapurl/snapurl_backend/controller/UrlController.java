package com.snapurl.snapurl_backend.controller;

import com.snapurl.snapurl_backend.dto.ShortenRequest;
import com.snapurl.snapurl_backend.dto.UrlResponse;
import com.snapurl.snapurl_backend.entity.User;
import com.snapurl.snapurl_backend.service.UrlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class UrlController {

    private final UrlService urlService;

    @PostMapping(value = "/api/urls/shorten", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UrlResponse> shortenUrl(
            @Valid @RequestBody ShortenRequest request,
            @AuthenticationPrincipal User user
    ) {
        UrlResponse response = urlService.shortenUrl(request, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        String originalUrl = urlService.resolveUrl(shortCode);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }

    @GetMapping(value = "/api/urls/my", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<UrlResponse>> getMyUrls(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(urlService.getUrlsByUser(user));
    }

    @DeleteMapping("/api/urls/{shortCode}")
    public ResponseEntity<Void> deleteUrl(
            @PathVariable String shortCode,
            @AuthenticationPrincipal User user
    ) {
        urlService.deleteUrl(shortCode, user);
        return ResponseEntity.noContent().build();
    }
}
