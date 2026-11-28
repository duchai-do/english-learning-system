package com.englishlearning.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record QuizSubmissionResponse(

        Long resultId,
        Long quizId,
        String quizTitle,

        Integer totalQuestions,
        Integer correctAnswers,
        Integer incorrectAnswers,
        Integer unansweredQuestions,

        Long totalPoints,
        Long earnedPoints,

        BigDecimal score,
        BigDecimal passingScore,
        Boolean passed,

        Integer durationSeconds,
        LocalDateTime submittedAt,

        String message

) {
}