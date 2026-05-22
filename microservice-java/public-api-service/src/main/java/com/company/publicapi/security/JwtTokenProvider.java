package com.company.publicapi.security;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.company.publicapi.domain.entity.RevokedToken;
import com.company.publicapi.repository.RevokedTokenRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
@Component
public class JwtTokenProvider {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);

    private final JwtConfig jwtConfig;
    private final RevokedTokenRepository revokedTokenRepository;
    private final SecretKey signingKey;

    public JwtTokenProvider(JwtConfig jwtConfig,
                            RevokedTokenRepository revokedTokenRepository) {
        this.jwtConfig = jwtConfig;
        this.revokedTokenRepository = revokedTokenRepository;
        // La clave se construye UNA sola vez al iniciar el servicio
        this.signingKey = Keys.hmacShaKeyFor(
                jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8)
        );
    }

    public String generateToken(UserPrincipal principal) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtConfig.getExpirationMs());

        return Jwts.builder()
                .id(UUID.randomUUID().toString())           // jti — OWASP: requerido para denylist
                .subject(principal.getId().toString())      // sub — UUID del usuario
                .issuer(jwtConfig.getIssuer())              // iss — OWASP: requerido
                .audience().add(jwtConfig.getIssuer()).and()// aud — OWASP: requerido
                .claim("email", principal.getUsername())
                .claim("role", principal.getAuthorities()
                        .iterator().next().getAuthority()
                        .replace("ROLE_", ""))
                .issuedAt(now)                              // iat
                .notBefore(now)                             // nbf — OWASP: requerido
                .expiration(expiry)                         // exp — OWASP: requerido
                .signWith(signingKey, Jwts.SIG.HS256)       // Algoritmo hardcodeado — OWASP: nunca del header
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Claims claims = parseClaims(token);

            // OWASP: verificar issuer
            if (!jwtConfig.getIssuer().equals(claims.getIssuer())) {
                log.warn("JWT validation failed: invalid issuer");
                return false;
            }

            // OWASP: verificar audience
            if (!claims.getAudience().contains(jwtConfig.getIssuer())) {
                log.warn("JWT validation failed: invalid audience");
                return false;
            }

            // OWASP: verificar denylist
            String jti = claims.getId();
            if (revokedTokenRepository.existsByJti(jti)) {
                log.warn("JWT validation failed: token has been revoked");
                return false;
            }

            return true;

        } catch (ExpiredJwtException e) {
            log.warn("JWT validation failed: token expired");
        } catch (JwtException e) {
            log.warn("JWT validation failed: {}", e.getMessage());
        }
        return false;
    }

    public void revokeToken(String token) {
        try {
            Claims claims = parseClaims(token);
            LocalDateTime expiresAt = claims.getExpiration()
                    .toInstant()
                    .atOffset(ZoneOffset.UTC)
                    .toLocalDateTime();

            revokedTokenRepository.save(
                    new RevokedToken(claims.getId(), expiresAt)
            );
        } catch (JwtException e) {
            log.warn("Could not revoke token: {}", e.getMessage());
        }
    }

    public String extractSubject(String token) {
        return parseClaims(token).getSubject();
    }

    public String extractJti(String token) {
        return parseClaims(token).getId();
    }

    private Claims parseClaims(String token) {
        // OWASP: algoritmo hardcodeado en el servidor, nunca leído del header del token
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    public long getExpirationMs() {
        return jwtConfig.getExpirationMs();
}
}
