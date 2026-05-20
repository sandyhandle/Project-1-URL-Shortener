package com.sandyhandle.urlshortener.controller;

import com.sandyhandle.urlshortener.model.Url;
import com.sandyhandle.urlshortener.service.UrlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@RestController
public class UrlController {

    @Autowired
    private UrlService urlService;

    /**
     * Health Check — GET /health
     * Response: { "status": "UP", "timestamp": "2026-05-19T12:00:00" }
     *
     * WHY: Before debugging any endpoint, always check if the app itself
     * is alive. This also gets used by AWS load balancers later to know
     * if your instance is healthy.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new LinkedHashMap<String, String>();
        response.put("status", "UP");
        response.put("service", "url-shortener");
        response.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint 1: Shorten a URL
     * POST /shorten
     * Request body: { "url": "https://www.example.com/very/long" }
     * Response:    { "shortUrl": "http://localhost:8080/aB3xYz" }
     */
    @PostMapping("/shorten")
    public ResponseEntity<Map<String, String>> shortenUrl(@RequestBody Map<String, String> body) {
        String originalUrl = body.get("url");

        if (originalUrl == null || originalUrl.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "URL is required"));
        }

        Url saved = urlService.shortenUrl(originalUrl);
        String shortUrl = "http://localhost:8080/" + saved.getShortCode();

        return ResponseEntity.ok(Collections.singletonMap("shortUrl", shortUrl));
    }

    /**
     * Endpoint 2: Redirect to original URL
     * GET /{shortCode}
     * Example: GET /aB3xYz
     * Response: 302 redirect to original URL
     */
    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        Optional<Url> url = urlService.getOriginalUrl(shortCode);

        if (!url.isPresent()) {
            return ResponseEntity.notFound().build();  // 404 if code doesn't exist
        }

        // 302 = "Found" — tells the browser to go to this new location
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(url.get().getOriginalUrl()))
                .build();
    }


}
