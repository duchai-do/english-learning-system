package com.englishlearning.backend.dto;

public record LessonDetailResponse(
        Long id,
        Long topicId,
        String topicName,
        String title,
        String description,
        String content,
        String level,
        Integer sortOrder
) {
}