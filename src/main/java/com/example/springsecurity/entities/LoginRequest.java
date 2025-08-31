package com.example.springsecurity.entities;

import jakarta.validation.constraints.NotNull;

public record LoginRequest(
        @NotNull(message = "Username shouldn't be null")
        String username,
        @NotNull(message = "Password shouldn't be null")
        String password
) {
}
