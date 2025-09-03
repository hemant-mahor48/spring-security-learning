package com.example.springsecurity.mapper;

import com.example.springsecurity.entities.Roles;
import com.example.springsecurity.entities.User;
import com.example.springsecurity.entities.UserRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class UserMapper {

    private final PasswordEncoder passwordEncoder;

    Set<Roles> roles = new HashSet<>();

    public User toUser(@Valid UserRequest userRequest) {
        roles.add(userRequest.role().equals("user") ? Roles.USER : Roles.ADMIN );
        return User.builder()
                .id(userRequest.id())
                .username(userRequest.username())
                .password(passwordEncoder.encode(userRequest.password()))
                .email(userRequest.email())
                .role(roles)
                .enabled(userRequest.enabled())
                .build();
    }
}
