package com.example.springsecurity.services;

import com.example.springsecurity.entities.*;
import com.example.springsecurity.mapper.UserMapper;
import com.example.springsecurity.repositories.UserRepository;
import com.example.springsecurity.util.AuthUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final AuthUtil authUtil;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public LoginResponse loginUser(@Valid LoginRequest loginRequest) {
        var userFromDB = userRepository.findByUsername(loginRequest.username()).orElseThrow();
        if(userFromDB.isEnabled()) {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.username(), loginRequest.password())
            );

            User user = (User) authentication.getPrincipal();

            String token = authUtil.getJwtToken(user.getUsername());

            return LoginResponse.builder()
                    .jwtToken(token)
                    .username(user.getUsername())
                    .build();
        } else {
            throw new RuntimeException("User is not enabled");
        }
    }

    public Long registerUser(@Valid UserRequest userRequest) {
        if (userRepository.existsByUsername(userRequest.username())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(userRequest.email())) {
            throw new RuntimeException("Email already exists");
        }
        return userRepository.save(userMapper.toUser(userRequest)).getId();
    }

    public ResponseEntity<LoginResponse> handleOauth2LoginRequest(OAuth2User user, String registrationId) {
        AuthProviderType providerType = authUtil.getAuthProviderTypeFromRegistrationId(registrationId);
        String providerId = authUtil.getProviderIdFromOauth2User(user, registrationId);

        if (providerType == null || providerId == null || providerId.isBlank()) {
            throw new IllegalArgumentException("Missing provider information from OAuth2 login");
        }

        User userFromDB = userRepository.findByProviderIdAndProviderType(providerId, providerType).orElse(null);

        if (userFromDB != null) {
            boolean changed = false;
            String email = authUtil.extractEmail(user).orElse(null);
            if (email != null && !email.equals(userFromDB.getEmail())) {
                userFromDB.setEmail(email);
                changed = true;
            }
            String username = authUtil.deriveUsernameFromProvider(user, registrationId, providerId);
            if (username != null && !username.equals(userFromDB.getUsername())) {
                userFromDB.setUsername(username);
                changed = true;
            }
            if (changed) {
                userRepository.save(userFromDB);
            }
            // continue the authentication flow with userFromDB
            return new ResponseEntity<>(LoginResponse.builder()
                    .username(username)
                    .jwtToken(authUtil.getJwtToken(username))
                    .build(), HttpStatus.OK);
        }

        // Provision new user
        String username = authUtil.deriveUsernameFromProvider(user, registrationId, providerId);
        String email = authUtil.extractEmail(user).orElse(username + "@no-email." + registrationId + ".local");
        String generatedPassword = passwordEncoder.encode(UUID.randomUUID().toString());
        String defaultRole = "ROLE_USER";

        User newUser = User.builder()
                .username(username)
                .password(generatedPassword)
                .email(email)
                .role(Set.of(Roles.ADMIN))
                .enabled(true)
                .providerId(providerId)
                .providerType(providerType)
                .build();

        try {
            userRepository.save(newUser);
        } catch (DataIntegrityViolationException ex) {
            User existing = userRepository.findByProviderIdAndProviderType(providerId, providerType)
                    .orElseThrow(() -> new IllegalStateException("User creation failed and user not found after retry", ex));
        }
        return new ResponseEntity<>(LoginResponse.builder()
                .username(username)
                .jwtToken(authUtil.getJwtToken(username))
                .build(), HttpStatus.OK);
    }
}
