package com.englishlearning.backend.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        Long expiresIn,
        String username,
        String role
) {
}