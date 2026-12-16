package vn.io.baohuynh.minibank.shared.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.io.baohuynh.minibank.shared.error.BusinessRuleException;
import vn.io.baohuynh.minibank.support.IntegrationTest;

@TestPropertySource(properties = {
        "minibank.security.enabled=true",
        "minibank.security.jwt-secret=" + ApiSecurityTest.TEST_KEY
})
@Import(ApiSecurityTest.CheckerEndpoint.class)
class ApiSecurityTest extends IntegrationTest {

    static final String TEST_KEY = "dGVzdC1vbmx5LWtleS1mb3ItbWluaWJhbmsvand0LXRlc3Rz";
    private static final String CHECKER_URL = "/api/v1/security-test/checker";

    @Autowired
    private MockMvc mvc;

    @Test
    void missingBearerTokenUsesProblemDetailAndKeepsRequestId() throws Exception {
        mvc.perform(get("/api/v1/customers").header("X-Request-Id", "security-test-1"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
                .andExpect(header().string("X-Request-Id", "security-test-1"))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void rejectsWrongSignatureExpiredTokenWrongAudienceAndRefreshToken() throws Exception {
        byte[] wrongKey = new byte[32];
        Instant future = Instant.now().plusSeconds(300);
        List<String> invalidTokens = List.of(
                encode(wrongKey, "minibank-api", "access", future, "CHECKER"),
                token("minibank-api", "access", Instant.now().minusSeconds(120), "CHECKER"),
                token("different-api", "access", future, "CHECKER"),
                token("minibank-api", "refresh", future, "CHECKER"));
        for (String invalidToken : invalidTokens) {
            mvc.perform(get(CHECKER_URL).header(HttpHeaders.AUTHORIZATION, "Bearer " + invalidToken))
                    .andExpect(status().isUnauthorized())
                    .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer error=\"invalid_token\""))
                    .andExpect(jsonPath("$.status").value(401));
        }
    }

    @Test
    void acceptsValidAccessTokenAndEnforcesRequiredRole() throws Exception {
        Instant expiry = Instant.now().plusSeconds(300);
        mvc.perform(get(CHECKER_URL)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("minibank-api", "access", expiry, "TELLER")))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403));

        mvc.perform(get(CHECKER_URL)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("minibank-api", "access", expiry, "CHECKER")))
                .andExpect(status().isOk());
    }

    @Test
    void actuatorHealthRemainsAccessibleWithoutToken() throws Exception {
        mvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void returnsActual422ForBusinessRulesAnd500ForUnexpectedErrors() throws Exception {
        String accessToken = token("minibank-api", "access", Instant.now().plusSeconds(300), "CHECKER");

        mvc.perform(get(CHECKER_URL + "/business-error").header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
                .andExpect(status().isUnprocessableContent())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.detail").value("Vượt hạn mức"));

        mvc.perform(get(CHECKER_URL + "/system-error")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                        .header("X-Request-Id", "system-error-1"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(header().string("X-Request-Id", "system-error-1"))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.detail").value(
                        "Hệ thống gặp lỗi. Gửi mã X-Request-Id cho bộ phận hỗ trợ để tra cứu."));
    }

    private String token(String audience, String purpose, Instant expiry, String role) {
        return encode(Base64.getDecoder().decode(TEST_KEY), audience, purpose, expiry, role);
    }

    private String encode(byte[] key, String audience, String purpose, Instant expiry, String role) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("minibank")
                .subject("training-user")
                .audience(List.of(audience))
                .expiresAt(expiry)
                .claim("token_use", purpose)
                .claim("roles", List.of(role))
                .build();
        NimbusJwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    @TestComponent
    @RestController
    static class CheckerEndpoint {
        @GetMapping(CHECKER_URL)
        @PreAuthorize("hasRole('CHECKER')")
        public String check() {
            return "ok";
        }

        @GetMapping(CHECKER_URL + "/business-error")
        void rejectBusinessOperation() {
            throw new TestBusinessRuleException();
        }

        @GetMapping(CHECKER_URL + "/system-error")
        void failUnexpectedly() {
            throw new IllegalArgumentException("Chi tiết nội bộ của lỗi kiểm thử");
        }
    }

    private static class TestBusinessRuleException extends BusinessRuleException {
        TestBusinessRuleException() {
            super("Vượt hạn mức");
        }
    }
}
