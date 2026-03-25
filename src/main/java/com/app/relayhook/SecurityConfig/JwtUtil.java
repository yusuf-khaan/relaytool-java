package com.app.relayhook.SecurityConfig;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.app.relayhook.Models.BlackListedJWT;
import com.app.relayhook.Repository.BlackListedJwtRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class JwtUtil {

    // @SuppressWarnings("deprecation")
    // private final SecretKey secretKey =
    // Keys.secretKeyFor(SignatureAlgorithm.HS256);

    private final SecretKey secretKey;
    private final SecretKey secretKeyTwo;
    private static final long EXPIRATION_MILLIS = 1000L * 60 * 60 * 24 * 7; // 7 days
    private static final long PASSWORD_RESET_EXPIRATION_MILLIS = 1000L * 60 * 60 * 5; // 5 hours
    private static final long REGISTRATION_APPROVAL_EXPIRATION_MILLIS = 1000L * 60 * 60 * 24; // 24 hours

    @Autowired
    private final BlackListedJwtRepository blackListedJWTRepository;

    public JwtUtil(@Value("${spring.jwt.secret}") String secret, @Value("${spring.jwt.secret.two}") String secretTwo, BlackListedJwtRepository blackListedJWTRepository) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalArgumentException("JWT secret key must be at least 32 characters long");
        }
        if (secretTwo == null || secretTwo.length() < 32) {
            throw new IllegalArgumentException("JWT secret two must be at least 32 characters long");
        }
        // logger.info("JWT Secret Key Length: {}", secret.length());
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.secretKeyTwo = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.blackListedJWTRepository = blackListedJWTRepository;
    }

    public String generateToken(String email) {
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_MILLIS))
                .signWith(secretKey)
                .compact();
    }

    public String extractEmail(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean isTokenExpired(String token) {
        Date expiration = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getExpiration();

        return expiration.before(new Date());
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            String email = claims.getSubject();
            return (email.equals(userDetails.getUsername()) && !isTokenExpired(token));
        } catch (ExpiredJwtException e) {
            System.out.println("JWT Token is expired: " + e.getMessage());
        } catch (UnsupportedJwtException e) {
            System.out.println("JWT Token is unsupported: " + e.getMessage());
        } catch (MalformedJwtException e) {
            System.out.println("JWT Token is malformed: " + e.getMessage());
        } catch (SignatureException e) {
            System.out.println("JWT Signature validation failed: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("JWT Token is missing or invalid: " + e.getMessage());
        }
        return false;
    }

    public boolean throwErrorOnJwtBlackListedToken(String token) {
        Boolean exist = blackListedJWTRepository.existsByToken(token);
        if(exist){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Some unknown error occurred. Please try again or contact support.");
        }
        return exist;
    }

    public Claims parseAllClaims(String token) { // authenticate adn extract detail of jwt
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String generateLocalStorageTokens(String email, Map<String, String> customClaims) {
        JwtBuilder builder = Jwts.builder()
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 60)) // 1 hour
                .claims(customClaims);

        if (email != null && !email.isBlank()) {
            builder.subject(email);
        }

        return builder.signWith(secretKeyTwo).compact();
    }

    public Claims parseAllClaimsForSecretKeyTwo(String token) { // authenticate adn extract detail of jwt
        return Jwts.parser()
                .verifyWith(secretKeyTwo)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String generatePasswordResetConfirmationToken(Long userId, String email) {
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + PASSWORD_RESET_EXPIRATION_MILLIS))
                .claim("userId", userId)
                .claim("type", "PASSWORD_RESET_CONFIRM")
                .signWith(secretKey)
                .compact();
    }

    public Claims parsePasswordResetConfirmationToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String generateRegistrationApprovalToken(String email, String passwordHash) {
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + REGISTRATION_APPROVAL_EXPIRATION_MILLIS))
                .claim("passwordHash", passwordHash)
                .claim("type", "REGISTRATION_APPROVAL")
                .signWith(secretKey)
                .compact();
    }

    public Claims parseRegistrationApprovalToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

}
