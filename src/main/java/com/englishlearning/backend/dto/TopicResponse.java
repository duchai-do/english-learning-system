package com.englishlearning.backend.dto;

public record TopicResponse(
        Long id,
        String name,
        String description,
        String imageUrl,
        Integer sortOrder
) {
}