package com.snapurl.snapurl_backend.repository;

import com.snapurl.snapurl_backend.entity.ShortenedUrl;
import com.snapurl.snapurl_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShortenedUrlRepository extends JpaRepository<ShortenedUrl, Long> {

    Optional<ShortenedUrl> findByShortCode(String shortCode);

    List<ShortenedUrl> findByUser(User user);

    void deleteByShortCodeAndUser(String shortCode, User user);

    boolean existsByShortCode(String shortCode);
}
