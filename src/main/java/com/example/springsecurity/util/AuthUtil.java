package com.example.springsecurity.util;

import com.example.springsecurity.entities.AuthProviderType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;

@Component
@Slf4j
public class AuthUtil {

    @Value("${jwt.secretKey}")
    private String secretKey;

    public SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(Base64.getDecoder().decode(secretKey));
    }

    public String getJwtToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000*60*10))
                .signWith(getSecretKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getSubject();
    }

    public AuthProviderType getAuthProviderTypeFromRegistrationId(String registrationId) {
        return switch(registrationId.toLowerCase()){
            case "facebook" -> AuthProviderType.FACEBOOK;
            case "twitter" -> AuthProviderType.TWITTER;
            case "google" -> AuthProviderType.GOOGLE;
            case "github" -> AuthProviderType.GITHUB;
            case "email" -> AuthProviderType.EMAIL;
            default -> throw new IllegalArgumentException("Invalid registration id");
        };
    }

    public String getProviderIdFromOauth2User(OAuth2User user, String registrationId) {
        String providerId = switch (registrationId.toLowerCase()){
            case "google" -> user.getAttribute("sub");
            case "github" -> Objects.requireNonNull(user.getAttribute("id")).toString();
            default -> {
                log.error("Unsupported registration id: {}", registrationId);
                throw new IllegalArgumentException("Unsupported registration id");
            }
        };

        if(providerId == null || providerId.isBlank()){
            log.error("Unable to retrieve provider id from Oauth2 provider");
            throw new IllegalStateException("Unable to retrieve provider id");
        }
        return providerId;
    }

    public Optional<String> extractEmail(OAuth2User user) {
        Object emailObj = user.getAttributes().get("email");
        if (emailObj instanceof String && !((String) emailObj).isBlank()) {
            return Optional.of((String) emailObj);
        }
        return Optional.empty();
    }

    public String deriveUsernameFromProvider(OAuth2User user, String registrationId, String providerId) {
        Object login = user.getAttributes().get("login"); // github
        if (login instanceof String && !((String) login).isBlank()) {
            return registrationId + "_" + ((String) login);
        }
        Object name = user.getAttributes().get("name");
        if (name instanceof String && !((String) name).isBlank()) {
            return registrationId + "_" + ((String) name).trim().replaceAll("\\s+", "_");
        }
        return registrationId + "_user_" + providerId;
    }
}
