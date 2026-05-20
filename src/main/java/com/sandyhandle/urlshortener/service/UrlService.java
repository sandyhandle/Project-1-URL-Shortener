package com.sandyhandle.urlshortener.service;

import com.sandyhandle.urlshortener.model.Url;
import com.sandyhandle.urlshortener.repository.UrlRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service  // Marks this as a Spring-managed service component
public class UrlService {

    @Autowired  // Spring automatically injects the repository — you don't create it with "new"
    private UrlRepository urlRepository;

    /**
     * Creates a short code and saves the mapping to DB.
     * Called when user wants to shorten a URL.
     */
    public Url shortenUrl(String originalUrl) {

        // Generate a unique 6-char code, retry if collision happens
        // WHY: UUID is random — very unlikely but two URLs COULD get
        // the same 6 chars. This loop retries until we get a unique one.
        String shortCode;
        do {
            shortCode = UUID.randomUUID()
                    .toString()
                    .replace("-", "")  // remove dashes
                    .substring(0, 6);  // take first 6 chars
        } while (urlRepository.findByShortCode(shortCode).isPresent());

        // Builder pattern from Lombok @Builder — cleaner than setters
        Url url = Url.builder()
                .originalUrl(originalUrl)
                .shortCode(shortCode)
                .build();

        return urlRepository.save(url);
    }

    public Optional<Url> getOriginalUrl(String shortCode) {
        return urlRepository.findByShortCode(shortCode);
    }
}
