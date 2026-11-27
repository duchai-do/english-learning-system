package com.englishlearning.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

public record UserProfileResponse(
        Long id,
        String username,
        String email,
        String fullName,
        String avatarUrl,
        List<String> roles,
        Boolean status,
        LocalDateTime createdAt
) {
}