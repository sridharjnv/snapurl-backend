package com.snapurl.snapurl_backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UrlResponse {

    @JsonProperty("short_code")
    private String shortCode;

    @JsonProperty("short_url")
    private String shortUrl;

    @JsonProperty("original_url")
    private String originalUrl;

    @JsonProperty("click_count")
    private Long clickCount;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("expires_at")
    private LocalDateTime expiresAt;
}
