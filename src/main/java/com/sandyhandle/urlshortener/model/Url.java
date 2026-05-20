package com.sandyhandle.urlshortener.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "urls")      // The actual table name in Oracle Temporarily
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Url {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
            generator = "url_seq")
    @SequenceGenerator(name = "url_seq",
            sequenceName = "url_seq",
            allocationSize = 1,
            initialValue = 1)
    private Long id;

    @Column(name = "short_code", nullable = false, unique = true, length = 10)
    private String shortCode;    // e.g. "aB3xYz"

    @Column(name = "original_url", nullable = false, length = 2048)
    private String originalUrl;  // e.g. "https://www.google.com/very/long/url"

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist   // This method runs automatically BEFORE saving to DB
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
