package com.rayhan889.simbanking.shared.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import com.rayhan889.simbanking.shared.constant.JwtClaims;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

class RoleJwtAuthenticationConverterTest {

    private final RoleJwtAuthenticationConverter converter = new RoleJwtAuthenticationConverter();

    @Test
    void mapsRolesClaimToPrefixedAuthorities() {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "HS256")
                .subject(UUID.randomUUID().toString())
                .claim(JwtClaims.ROLES, List.of("TELLER"))
                .build();
        AbstractAuthenticationToken auth = converter.convert(jwt);
        assertThat(roleAuthorities(auth)).containsExactly("ROLE_TELLER");
    }

    @Test
    void tokenWithoutRolesGetsNoAuthorities() {
        Jwt jwt = Jwt.withTokenValue("t").header("alg", "HS256").subject("s").build();
        assertThat(roleAuthorities(converter.convert(jwt))).isEmpty();
    }

    private static List<String> roleAuthorities(AbstractAuthenticationToken auth) {
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith(JwtClaims.AUTHORITY_PREFIX))
                .toList();
    }
}
