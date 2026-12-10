package com.taskflow.api.security;

import com.taskflow.api.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtProvider {

    private static final String SUBJECT_ROLE_SEPARATOR = ":";
    private static final String ROLE_AUTHORITY_PREFIX = "ROLE_";

    private final SecretKey key;
    private final long expirationMs;

    public JwtProvider(
            @Value("${taskflow.security.jwt.secret}") String secret,
            @Value("${taskflow.security.jwt.expiration-ms:28800000}") long expirationMs
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String generateToken(String username) {
        return generateToken(Map.of(), username);
    }

    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        String role = extractRole(userDetails, extraClaims);
        return generateToken(extraClaims, userDetails.getUsername(), role);
    }

    public String generateToken(Map<String, Object> extraClaims, String username, String role) {
        String normalizedRole = User.normalizeRole(role);
        String subject = formatSubject(username, normalizedRole);
        return buildToken(extraClaims, subject);
    }

    public String generateToken(Map<String, Object> extraClaims, String username) {
        Object roleClaim = extraClaims != null ? extraClaims.get("role") : null;
        String subject = roleClaim != null && !roleClaim.toString().isBlank()
                ? formatSubject(username, User.normalizeRole(roleClaim.toString()))
                : username;
        return buildToken(extraClaims, subject);
    }

    private String buildToken(Map<String, Object> extraClaims, String subject) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);
        return Jwts.builder()
                .claims(extraClaims != null ? extraClaims : Map.of())
                .subject(subject)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    public String getSubjectFromToken(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public String getUsernameFromToken(String token) {
        String subject = getSubjectFromToken(token);
        if (subject == null) {
            return null;
        }
        int separatorIndex = subject.lastIndexOf(SUBJECT_ROLE_SEPARATOR);
        return separatorIndex > 0 ? subject.substring(0, separatorIndex) : subject;
    }

    public String getRoleFromToken(String token) {
        Claims claims = extractAllClaims(token);
        String subject = claims.getSubject();
        if (subject != null) {
            int separatorIndex = subject.lastIndexOf(SUBJECT_ROLE_SEPARATOR);
            if (separatorIndex > 0 && separatorIndex < subject.length() - 1) {
                return subject.substring(separatorIndex + 1);
            }
        }
        return claims.get("role", String.class);
    }

    public boolean validateToken(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            String username = getUsernameFromToken(token);
            return username != null
                    && username.equalsIgnoreCase(userDetails.getUsername())
                    && !isTokenExpired(token);
        } catch (Exception ex) {
            return false;
        }
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    private String extractRole(UserDetails userDetails, Map<String, Object> extraClaims) {
        if (userDetails != null && userDetails.getAuthorities() != null) {
            for (GrantedAuthority authority : userDetails.getAuthorities()) {
                String value = authority.getAuthority();
                if (value != null && !value.isBlank()) {
                    String rawRole = value.startsWith(ROLE_AUTHORITY_PREFIX)
                            ? value.substring(ROLE_AUTHORITY_PREFIX.length())
                            : value;
                    return User.normalizeRole(rawRole);
                }
            }
        }
        Object roleClaim = extraClaims != null ? extraClaims.get("role") : null;
        return roleClaim != null ? User.normalizeRole(roleClaim.toString()) : User.DEFAULT_ROLE;
    }

    private String formatSubject(String username, String role) {
        String cleanUsername = username == null ? "" : username.trim();
        String suffix = SUBJECT_ROLE_SEPARATOR + role.toUpperCase(Locale.ROOT);
        return cleanUsername.endsWith(suffix) ? cleanUsername : cleanUsername + suffix;
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
