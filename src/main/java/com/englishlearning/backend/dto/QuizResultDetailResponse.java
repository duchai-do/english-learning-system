package com.englishlearning.backend.dto;

public record QuizResultDetailResponse(

        Long questionId,
        String questionText,
        Integer sortOrder,

        Long selectedAnswerId,
        String selectedAnswerText,

        Long correctAnswerId,
        String correctAnswerText,

        Boolean isCorrect,
        Integer pointsEarned,
        String explanation

) {
}