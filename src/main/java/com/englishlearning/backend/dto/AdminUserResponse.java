package com.englishlearning.backend.dto;

import java.time.LocalDateTime;

public record AdminUserResponse(

        Long id,
        String username,
        String email,
        String fullName,
        String avatarUrl,
        String role,
        Boolean status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}