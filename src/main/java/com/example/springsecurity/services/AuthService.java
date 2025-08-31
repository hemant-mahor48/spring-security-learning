package com.example.springsecurity.services;

import com.example.springsecurity.entities.LoginRequest;
import com.example.springsecurity.entities.LoginResponse;
import com.example.springsecurity.entities.User;
import com.example.springsecurity.entities.UserRequest;
import com.example.springsecurity.mapper.UserMapper;
import com.example.springsecurity.repositories.UserRepository;
import com.example.springsecurity.util.AuthUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final AuthUtil authUtil;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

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
}
