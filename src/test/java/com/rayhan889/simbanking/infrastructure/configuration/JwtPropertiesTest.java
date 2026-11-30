package com.rayhan889.simbanking.infrastructure.configuration;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import com.rayhan889.simbanking.TestTokens;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

class JwtPropertiesTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsValidProperties() {
        JwtProperties p = new JwtProperties(TestTokens.SECRET, 600_000, new JwtProperties.Refresh(604_800_000));
        assertThat(validator.validate(p)).isEmpty();
    }

    @Test
    void rejectsShortSecret() {
        JwtProperties p = new JwtProperties("short", 600_000, new JwtProperties.Refresh(604_800_000));
        assertThat(validator.validate(p)).hasSize(1);
    }

    @Test
    void rejectsNonPositiveExpirations() {
        JwtProperties p = new JwtProperties(TestTokens.SECRET, 0, new JwtProperties.Refresh(-1));
        assertThat(validator.validate(p)).hasSize(2);
    }

    @Test
    void convertsMillisToDuration() {
        JwtProperties p = new JwtProperties(TestTokens.SECRET, 600_000, new JwtProperties.Refresh(604_800_000));
        assertThat(p.accessTokenTtl()).isEqualTo(Duration.ofMinutes(10));
        assertThat(p.refreshTokenTtl()).isEqualTo(Duration.ofDays(7));
    }
}
