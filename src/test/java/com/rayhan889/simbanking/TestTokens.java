package com.rayhan889.simbanking;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import javax.crypto.spec.SecretKeySpec;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.rayhan889.simbanking.shared.constant.JwtClaims;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

public final class TestTokens {

    public static final String SECRET = "test-secret-key-test-secret-key-0123456789";
    public static final String OTHER_SECRET = "another-secret-another-secret-9876543210";

    private TestTokens() {
    }

    public static String sign(String secret, String issuer, Instant issuedAt, Instant expiresAt, UUID subject,
            List<String> roles) {
        NimbusJwtEncoder encoder = new NimbusJwtEncoder(
                new ImmutableSecret<>(new SecretKeySpec(secret.getBytes(), "HmacSHA256")));
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(subject.toString())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim(JwtClaims.ROLES, roles)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public static String valid(UUID subject, String role) {
        Instant now = Instant.now();
        return sign(SECRET, JwtClaims.ISSUER, now, now.plusSeconds(300), subject, List.of(role));
    }
}
