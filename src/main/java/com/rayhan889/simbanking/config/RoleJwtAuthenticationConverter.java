package com.rayhan889.simbanking.config;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

public class RoleJwtAuthenticationConverter extends JwtAuthenticationConverter {

    public RoleJwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName(JwtClaims.ROLES);
        authorities.setAuthorityPrefix(JwtClaims.AUTHORITY_PREFIX);
        setJwtGrantedAuthoritiesConverter(authorities);
    }
}
