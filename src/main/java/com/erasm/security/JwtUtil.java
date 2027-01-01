package com.erasm.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {
    private final SecretKey key;
    private final long lifetime;
    private final io.jsonwebtoken.JwtParser parser;
    private final ConcurrentHashMap<String, Long> revoked = new ConcurrentHashMap<>();

    public JwtUtil(@Value("${jwt.secret:}") String secret, @Value("${jwt.expiration}") long lifetime) {
        this.key = secret.isBlank() ? Jwts.SIG.HS256.key().build()
                : Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.lifetime = lifetime;
        this.parser = Jwts.parser().verifyWith(key).build();
    }

    // An HMAC fingerprint invalidates tokens after a password change or account reassignment.
    private SecretKey accountFingerprint(CustomUserDetails principal) {
        try {
            var mac = javax.crypto.Mac.getInstance("HmacSHA256");
            mac.init(new javax.crypto.spec.SecretKeySpec(key.getEncoded(), "HmacSHA256"));
            String identity = principal.getUser().getId() + ":" + principal.getEmployeeId()
                    + ":" + principal.getUser().getEmployee().getRole().getRoleName() + ":" + principal.getPassword();
            return Keys.hmacShaKeyFor(mac.doFinal(identity.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.GeneralSecurityException ex) {
            throw new IllegalStateException("Unable to initialize token signing", ex);
        }
    }

    public String generateToken(CustomUserDetails principal) {
        return Jwts.builder().id(UUID.randomUUID().toString()).subject(principal.getUsername())
                .issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + lifetime))
                .claim("account", java.util.Base64.getUrlEncoder().withoutPadding()
                        .encodeToString(accountFingerprint(principal).getEncoded()))
                .signWith(key).compact();
    }

    public Claims verify(String token) {
        Claims claims = parser.parseSignedClaims(token).getPayload();
        if (claims.getId() == null || claims.getExpiration() == null || claims.getSubject() == null
                || revoked.containsKey(claims.getId())) {
            throw new io.jsonwebtoken.JwtException("Invalid session");
        }
        return claims;
    }

    public boolean matches(Claims claims, CustomUserDetails principal) {
        return principal.isEnabled() && principal.getUsername().equals(claims.getSubject())
                && java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(accountFingerprint(principal).getEncoded())
                        .equals(claims.get("account", String.class));
    }

    public void revoke(Claims claims) {
        long now = System.currentTimeMillis();
        revoked.values().removeIf(expiry -> expiry <= now);
        revoked.put(claims.getId(), claims.getExpiration().getTime());
    }
}
