package com.englishlearning.backend.dto;

import java.time.LocalDateTime;

public record AdminLessonResponse(

        Long id,
        Long topicId,
        String topicName,

        String title,
        String description,
        String content,
        String level,

        Integer sortOrder,
        Boolean status,

        LocalDateTime createdAt

) {
}