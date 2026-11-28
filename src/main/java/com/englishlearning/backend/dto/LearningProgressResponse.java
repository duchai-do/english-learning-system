package com.englishlearning.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LearningProgressResponse(

        Long progressId,
        Long lessonId,
        String lessonTitle,

        Long topicId,
        String topicName,

        BigDecimal progressPercent,
        String status,

        LocalDateTime startedAt,
        LocalDateTime completedAt,
        LocalDateTime updatedAt

) {
}