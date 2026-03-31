package com.snapurl.snapurl_backend.service;

import com.snapurl.snapurl_backend.dto.ShortenRequest;
import com.snapurl.snapurl_backend.dto.UrlResponse;
import com.snapurl.snapurl_backend.entity.ShortenedUrl;
import com.snapurl.snapurl_backend.entity.User;
import com.snapurl.snapurl_backend.exception.DuplicateAliasException;
import com.snapurl.snapurl_backend.exception.UrlExpiredException;
import com.snapurl.snapurl_backend.exception.UrlNotFoundException;
import com.snapurl.snapurl_backend.repository.ShortenedUrlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UrlService {

    private final ShortenedUrlRepository urlRepository;

    @Value("${app.base-url}")
    private String baseUrl;

    private static final String BASE62_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int SHORT_CODE_LENGTH = 7;
    private static final SecureRandom RANDOM = new SecureRandom();

    @Transactional
    public UrlResponse shortenUrl(ShortenRequest request, User user) {
        String shortCode;

        if (request.getCustomAlias() != null && !request.getCustomAlias().isBlank()) {
            shortCode = request.getCustomAlias();
            if (urlRepository.existsByShortCode(shortCode)) {
                throw new DuplicateAliasException("Alias '" + shortCode + "' is already taken");
            }
        } else {
            shortCode = generateUniqueShortCode();
        }

        LocalDateTime expiresAt = null;
        if (request.getExpiresInDays() != null && request.getExpiresInDays() > 0) {
            expiresAt = LocalDateTime.now().plusDays(request.getExpiresInDays());
        }

        ShortenedUrl shortenedUrl = ShortenedUrl.builder()
                .shortCode(shortCode)
                .originalUrl(request.getOriginalUrl())
                .expiresAt(expiresAt)
                .user(user)
                .build();

        urlRepository.save(shortenedUrl);

        return mapToResponse(shortenedUrl);
    }

    @Transactional
    public String resolveUrl(String shortCode) {
        ShortenedUrl url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("Short URL not found: " + shortCode));

        if (url.getExpiresAt() != null && url.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new UrlExpiredException("This short URL has expired");
        }

        url.setClickCount(url.getClickCount() + 1);
        urlRepository.save(url);

        return url.getOriginalUrl();
    }

    public List<UrlResponse> getUrlsByUser(User user) {
        return urlRepository.findByUser(user).stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public void deleteUrl(String shortCode, User user) {
        ShortenedUrl url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("Short URL not found: " + shortCode));

        if (!url.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("You do not own this URL");
        }

        urlRepository.delete(url);
    }

    private String generateUniqueShortCode() {
        String code;
        do {
            code = generateRandomCode();
        } while (urlRepository.existsByShortCode(code));
        return code;
    }

    private String generateRandomCode() {
        StringBuilder sb = new StringBuilder(SHORT_CODE_LENGTH);
        for (int i = 0; i < SHORT_CODE_LENGTH; i++) {
            sb.append(BASE62_CHARS.charAt(RANDOM.nextInt(BASE62_CHARS.length())));
        }
        return sb.toString();
    }

    private UrlResponse mapToResponse(ShortenedUrl url) {
        return UrlResponse.builder()
                .shortCode(url.getShortCode())
                .shortUrl(baseUrl + "/" + url.getShortCode())
                .originalUrl(url.getOriginalUrl())
                .clickCount(url.getClickCount())
                .createdAt(url.getCreatedAt())
                .expiresAt(url.getExpiresAt())
                .build();
    }
}
