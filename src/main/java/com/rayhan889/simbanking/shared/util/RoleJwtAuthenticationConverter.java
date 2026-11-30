package com.rayhan889.simbanking.shared.util;

import com.rayhan889.simbanking.shared.constant.JwtClaims;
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
