package com.englishlearning.backend.dto;

import java.time.LocalDateTime;

public record AdminTopicResponse(

        Long id,
        String name,
        String description,
        String imageUrl,
        Integer sortOrder,
        Boolean status,
        LocalDateTime createdAt

) {
}