package com.rayhan889.simbanking.infrastructure.configuration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.rayhan889.simbanking.TestTokens;
import com.rayhan889.simbanking.application.handler.ApiAccessDeniedHandler;
import com.rayhan889.simbanking.application.handler.ApiAuthenticationEntryPoint;
import com.rayhan889.simbanking.application.handler.GlobalExceptionHandler;
import com.rayhan889.simbanking.shared.constant.JwtClaims;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(controllers = SecurityConfigTest.ProbeController.class)
@Import({SecurityConfig.class, JwtKeyConfig.class, ApiAuthenticationEntryPoint.class,
        ApiAccessDeniedHandler.class, GlobalExceptionHandler.class, SecurityConfigTest.ProbeController.class})
@ActiveProfiles("test")
class SecurityConfigTest {

    @Autowired
    private MockMvc mvc;

    private final UUID userId = UUID.randomUUID();

    @RestController
    static class ProbeController {

        @GetMapping("/api/v1/probe/me")
        String me(@AuthenticationPrincipal Jwt jwt) {
            return jwt.getSubject();
        }

        @GetMapping("/api/v1/probe/teller")
        @PreAuthorize("hasRole('TELLER')")
        String teller() {
            return "ok";
        }

        @PostMapping("/api/v1/auth/login")
        String login() {
            return "login";
        }
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    @Test
    void missingTokenIsUnauthorizedWithProblemBody() throws Exception {
        mvc.perform(get("/api/v1/probe/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Bearer"))
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
                .andExpect(jsonPath("$.retryable").value(false));
    }

    @Test
    void garbageTokenIsUnauthorized() throws Exception {
        mvc.perform(get("/api/v1/probe/me").header("Authorization", bearer("not-a-jwt")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validTokenReachesTheController() throws Exception {
        mvc.perform(get("/api/v1/probe/me").header("Authorization", bearer(TestTokens.valid(userId, "CUSTOMER"))))
                .andExpect(status().isOk())
                .andExpect(content().string(userId.toString()));
    }

    @Test
    void expiredTokenIsUnauthorized() throws Exception {
        Instant past = Instant.now().minusSeconds(3600);
        String token = TestTokens.sign(TestTokens.SECRET, JwtClaims.ISSUER, past, past.plusSeconds(60), userId,
                List.of("CUSTOMER"));
        mvc.perform(get("/api/v1/probe/me").header("Authorization", bearer(token)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenSignedWithAnotherSecretIsUnauthorized() throws Exception {
        Instant now = Instant.now();
        String token = TestTokens.sign(TestTokens.OTHER_SECRET, JwtClaims.ISSUER, now, now.plusSeconds(60), userId,
                List.of("TELLER"));
        mvc.perform(get("/api/v1/probe/teller").header("Authorization", bearer(token)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenWithWrongIssuerIsUnauthorized() throws Exception {
        Instant now = Instant.now();
        String token = TestTokens.sign(TestTokens.SECRET, "evil", now, now.plusSeconds(60), userId,
                List.of("TELLER"));
        mvc.perform(get("/api/v1/probe/me").header("Authorization", bearer(token)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void customerCannotCallTellerEndpoint() throws Exception {
        mvc.perform(get("/api/v1/probe/teller").header("Authorization", bearer(TestTokens.valid(userId, "CUSTOMER"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCESS_DENIED"));
    }

    @Test
    void tellerCanCallTellerEndpoint() throws Exception {
        mvc.perform(get("/api/v1/probe/teller").header("Authorization", bearer(TestTokens.valid(userId, "TELLER"))))
                .andExpect(status().isOk());
    }

    @Test
    void loginIsPublicForPostOnly() throws Exception {
        mvc.perform(post("/api/v1/auth/login")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/auth/login")).andExpect(status().isUnauthorized());
    }

    @Test
    void unknownPathDoesNotLeakExistenceToAnonymousCallers() throws Exception {
        mvc.perform(get("/api/v1/does-not-exist")).andExpect(status().isUnauthorized());
    }
}
