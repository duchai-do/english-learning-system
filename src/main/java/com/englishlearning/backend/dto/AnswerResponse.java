package com.englishlearning.backend.dto;

public record AnswerResponse(
        Long id,
        String answerText,
        Integer sortOrder
) {
}