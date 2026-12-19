package com.example.gatewayservice;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.time.Duration;
import java.time.Instant;

@RestController
class TokenController {
    private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(30);
    private final JwtEncoder encoder;

    TokenController(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    @PostMapping("/api/auth/token")
    ResponseEntity<Token> issue(Principal principal) {
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer(GatewaySecurityConfig.ISSUER)
                .subject(principal.getName()).issuedAt(now).expiresAt(now.plus(TOKEN_LIFETIME)).build();
        var token = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(new Token(token.getTokenValue(), "Bearer", TOKEN_LIFETIME.toSeconds()));
    }

    record Token(String accessToken, String tokenType, long expiresIn) {}
}
