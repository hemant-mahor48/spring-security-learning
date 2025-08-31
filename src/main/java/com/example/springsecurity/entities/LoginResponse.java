package com.example.springsecurity.entities;

import lombok.Builder;

@Builder
public record LoginResponse(
        String jwtToken,
        String username
) {
}
