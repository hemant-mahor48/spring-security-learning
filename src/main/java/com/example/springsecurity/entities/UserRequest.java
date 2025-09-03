package com.example.springsecurity.entities;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record UserRequest(
        Long id,

        @NotNull(message = "Username shouldn't be null")
        String username,

        @NotNull(message = "Password shouldn't be null")
        String password,

        @Email(message = "Enter a valid email")
        String email,

        @NotNull(message = "At least provide a role")
        Set<Roles> role,

        @NotNull(message = "Provide that user is enabled or not")
        Boolean enabled
) {
}
