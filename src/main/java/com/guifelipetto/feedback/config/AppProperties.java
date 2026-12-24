package com.guifelipetto.feedback.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        Security security,
        Ai ai,
        RateLimit rateLimit
) {
    public record Security(
            String jwtSecret,
            List<String> corsAllowedOrigins
    ) {}

    public record Ai(
            boolean enabled
    ) {}

    public record RateLimit(
            int maxRequests,
            int windowSeconds
    ) {}
}
