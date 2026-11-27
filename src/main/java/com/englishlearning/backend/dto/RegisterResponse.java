package com.englishlearning.backend.dto;

public record RegisterResponse(
        Long id,
        String username,
        String email,
        String fullName,
        String role,
        String message
) {
}