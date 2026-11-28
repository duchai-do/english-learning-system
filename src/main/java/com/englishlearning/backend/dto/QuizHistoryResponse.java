package com.englishlearning.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record QuizHistoryResponse(

        Long resultId,
        Long quizId,
        String quizTitle,

        BigDecimal score,
        Integer totalQuestions,
        Integer correctAnswers,

        Integer durationSeconds,
        Boolean passed,

        LocalDateTime startedAt,
        LocalDateTime submittedAt

) {
}