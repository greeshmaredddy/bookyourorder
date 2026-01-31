package com.bookyourorder.bookyourorder.user.util;

import com.bookyourorder.bookyourorder.common.exception.BusinessException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import java.util.Date;
import javax.crypto.SecretKey;

@Component
@Slf4j
public class JwtTokenUtil {
    
    @Value("${app.jwt.secret}")
    private String jwtSecret;
    
    @Value("${app.jwt.expiry-hours}")
    private Integer jwtExpiryHours;
    
    /**
     * Validate JWT configuration on application startup
     */
    @PostConstruct
    public void validateConfig() {
        if (jwtSecret == null || jwtSecret.isBlank()) {
            throw new IllegalArgumentException("JWT secret is not configured. Set 'app.jwt.secret' in application.properties");
        }
        if (jwtSecret.length() < 32) {
            log.warn("JWT secret is less than 32 characters. This is not recommended for production.");
        }
        if (jwtExpiryHours == null || jwtExpiryHours <= 0) {
            throw new IllegalArgumentException("JWT expiry hours must be greater than 0. Set 'app.jwt.expiry-hours' in application.properties");
        }
        log.info("JWT configuration validated successfully");
    }
    
    /**
     * Generate JWT token for user
     */
    public String generateToken(Long userId, String phoneNumber) {
        return generateToken(userId, phoneNumber, null);
    }
    
    /**
     * Generate JWT token for user with role
     */
    public String generateToken(Long userId, String phoneNumber, String role) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
            
            Date now = new Date();
            Date expiryDate = new Date(now.getTime() + (jwtExpiryHours * 60 * 60 * 1000));
            
            var builder = Jwts.builder()
                    .setSubject(String.valueOf(userId))
                    .claim("phoneNumber", phoneNumber)
                    .setIssuedAt(now)
                    .setExpiration(expiryDate);
            
            if (role != null) {
                builder.claim("role", role);
            }
            
            String token = builder
                    .signWith(key, SignatureAlgorithm.HS256)
                    .compact();
            
            log.info("JWT token generated for user: {} with role: {}", userId, role);
            return token;
        } catch (Exception e) {
            log.error("Error generating JWT token: ", e);
            throw new BusinessException("Failed to generate authentication token", "JWT_GENERATION_FAILED");
        }
    }
    
    /**
     * Validate JWT token
     */
    public boolean validateToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            log.error("Invalid JWT token: ", e);
            return false;
        }
    }
    
    /**
     * Extract userId from token
     */
    public Long getUserIdFromToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
            String userId = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();
            return Long.parseLong(userId);
        } catch (Exception e) {
            log.error("Error extracting user ID from token: ", e);
            return null;
        }
    }

    /**
     * Extract phoneNumber from token
     */
    public String getPhoneNumberFromToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
            String phoneNumber = (String) Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .get("phoneNumber");
            return phoneNumber;
        } catch (Exception e) {
            log.error("Error extracting phone number from token: ", e);
            return null;
        }
    }

    /**
     * Extract role from token
     */
    public String getRoleFromToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
            String role = (String) Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .get("role");
            return role;
        } catch (Exception e) {
            log.error("Error extracting role from token: ", e);
            return null;
        }
    }
    
    /**
     * Extract all claims from token
     */
    public Claims getClaimsFromToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            log.error("Error extracting claims from token: ", e);
            return null;
        }
    }
    
    /**
     * Check if token is valid (alias for validateToken for convenience)
     */
    public boolean isTokenValid(String token) {
        return validateToken(token);
    }
}
