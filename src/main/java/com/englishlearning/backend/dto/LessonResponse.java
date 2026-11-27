package com.englishlearning.backend.dto;

public record LessonResponse(
        Long id,
        Long topicId,
        String title,
        String description,
        String level,
        Integer sortOrder
) {
}