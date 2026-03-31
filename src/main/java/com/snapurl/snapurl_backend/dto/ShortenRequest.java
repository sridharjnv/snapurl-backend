package com.snapurl.snapurl_backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShortenRequest {

    @JsonProperty("original_url")
    @NotBlank(message = "URL is required")
    @URL(message = "Invalid URL format")
    private String originalUrl;

    @JsonProperty("custom_alias")
    private String customAlias;

    @JsonProperty("expires_in_days")
    private Integer expiresInDays;
}
