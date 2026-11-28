package com.englishlearning.backend.dto;

import java.math.BigDecimal;

public record AdminQuizResponse(

        Long id,

        Long lessonId,
        String lessonTitle,

        Long topicId,
        String topicName,

        String title,
        String description,

        Integer timeLimit,
        BigDecimal passingScore,

        Boolean status

) {
}