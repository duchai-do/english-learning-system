package com.englishlearning.backend.dto;

import java.math.BigDecimal;

public record QuizResponse(
        Long id,
        Long lessonId,
        String title,
        String description,
        Integer timeLimit,
        BigDecimal passingScore
) {
}