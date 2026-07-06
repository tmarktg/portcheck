package dev.marktruong.portcheck.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "test-secret-key-at-least-32-bytes-long-for-hs256";

    private final JwtService jwtService = new JwtService(SECRET, 60);

    @Test
    void issuedTokenRoundTripsWithExpectedClaims() {
        String token = jwtService.issue("jsmith", "OFFICER", 1L);

        Claims claims = jwtService.parseClaims(token);

        assertThat(claims.getSubject()).isEqualTo("jsmith");
        assertThat(claims.get("role", String.class)).isEqualTo("OFFICER");
        assertThat(((Number) claims.get("officerId")).longValue()).isEqualTo(1L);
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService alreadyExpired = new JwtService(SECRET, -1);
        String token = alreadyExpired.issue("jsmith", "OFFICER", 1L);

        assertThatThrownBy(() -> alreadyExpired.parseClaims(token))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void tokenSignedWithADifferentSecretIsRejected() {
        JwtService otherIssuer = new JwtService("a-completely-different-secret-key-32-bytes-plus", 60);
        String token = otherIssuer.issue("jsmith", "OFFICER", 1L);

        assertThatThrownBy(() -> jwtService.parseClaims(token))
                .isInstanceOf(SignatureException.class);
    }
}
