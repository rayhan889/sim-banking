package com.rayhan889.simbanking.infrastructure.configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import com.rayhan889.simbanking.TestTokens;
import com.rayhan889.simbanking.core.domain.Actor;
import com.rayhan889.simbanking.core.domain.Role;
import com.rayhan889.simbanking.shared.constant.JwtClaims;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

class JwtTokenIssuerTest {

    private final JwtProperties properties = new JwtProperties(TestTokens.SECRET, 600_000,
            new JwtProperties.Refresh(604_800_000));
    private final JwtKeyConfig keyConfig = new JwtKeyConfig(properties);
    private final JwtDecoder decoder = keyConfig.jwtDecoder(keyConfig.jwtSigningKey());
    private final JwtTokenIssuer issuer = new JwtTokenIssuer(keyConfig.jwtEncoder(keyConfig.jwtSigningKey()),
            properties, Clock.systemUTC());
    private final Actor actor = new Actor(UUID.randomUUID(), Role.TELLER);

    @Test
    void issuedTokenDecodesBackToTheSameActor() {
        Jwt jwt = decoder.decode(issuer.issueAccessToken(actor).value());
        assertThat(Actor.from(jwt)).isEqualTo(actor);
        assertThat(jwt.getClaimAsString("iss")).isEqualTo(JwtClaims.ISSUER);
    }

    @Test
    void expiryEqualsConfiguredTtl() {
        Jwt jwt = decoder.decode(issuer.issueAccessToken(actor).value());
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofMinutes(10));
    }

    @Test
    void everyTokenHasAUniqueId() {
        Jwt a = decoder.decode(issuer.issueAccessToken(actor).value());
        Jwt b = decoder.decode(issuer.issueAccessToken(actor).value());
        assertThat(a.getId()).isNotEqualTo(b.getId());
    }

    @Test
    void rejectsExpiredToken() {
        Instant past = Instant.now().minusSeconds(3600);
        String token = TestTokens.sign(TestTokens.SECRET, JwtClaims.ISSUER, past, past.plusSeconds(60),
                actor.userId(), List.of("TELLER"));
        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsTokenSignedWithAnotherSecret() {
        Instant now = Instant.now();
        String token = TestTokens.sign(TestTokens.OTHER_SECRET, JwtClaims.ISSUER, now, now.plusSeconds(60),
                actor.userId(), List.of("TELLER"));
        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsWrongIssuer() {
        Instant now = Instant.now();
        String token = TestTokens.sign(TestTokens.SECRET, "evil", now, now.plusSeconds(60), actor.userId(),
                List.of("TELLER"));
        assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsTamperedPayload() {
        String[] parts = issuer.issueAccessToken(actor).value().split("\\.");
        String forgedPayload = Base64.getUrlEncoder().withoutPadding().encodeToString("{\"sub\":\"x\"}".getBytes());
        String forged = parts[0] + "." + forgedPayload + "." + parts[2];
        assertThatThrownBy(() -> decoder.decode(forged)).isInstanceOf(JwtException.class);
    }
}
