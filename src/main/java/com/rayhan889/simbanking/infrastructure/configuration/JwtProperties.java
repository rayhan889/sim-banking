package com.rayhan889.simbanking.infrastructure.configuration;

import java.time.Duration;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        @NotBlank @Size(min = 32) String secret,
        @Positive long expiration,
        @Valid Refresh refresh) {

    public record Refresh(@Positive long expiration) {
    }

    public Duration accessTokenTtl() {
        return Duration.ofMillis(expiration);
    }

    public Duration refreshTokenTtl() {
        return Duration.ofMillis(refresh.expiration());
    }
}
