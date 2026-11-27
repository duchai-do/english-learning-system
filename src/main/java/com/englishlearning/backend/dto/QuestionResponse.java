package com.englishlearning.backend.dto;

import java.util.List;

public record QuestionResponse(
        Long id,
        Long quizId,
        String questionText,
        String questionType,
        String imageUrl,
        String audioUrl,
        Integer points,
        Integer sortOrder,
        List<AnswerResponse> answers
) {
}