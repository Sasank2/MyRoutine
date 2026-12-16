package com.myroutine.common.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configured browser origins for the SPA. Credentials are allowed, so a
 * wildcard origin is deliberately rejected.
 */
@ConfigurationProperties(prefix = "app.cors")
public record CorsProperties(List<String> allowedOrigins) {
    public CorsProperties {
        if (allowedOrigins == null || allowedOrigins.isEmpty()) {
            allowedOrigins = List.of("http://localhost:5173");
        } else {
            allowedOrigins = List.copyOf(allowedOrigins);
        }
        if (allowedOrigins.stream().anyMatch(origin -> origin.equals("*") || origin.isBlank())) {
            throw new IllegalArgumentException(
                    "app.cors.allowed-origins must contain explicit, non-blank origins when credentials are allowed");
        }
    }
}