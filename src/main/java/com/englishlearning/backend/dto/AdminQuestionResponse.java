package com.englishlearning.backend.dto;

import java.util.List;

public record AdminQuestionResponse(

        Long id,
        Long quizId,
        String quizTitle,

        String questionText,
        String questionType,

        String imageUrl,
        String audioUrl,
        String explanation,

        Integer points,
        Integer sortOrder,

        List<AnswerItem> answers

) {

    public record AnswerItem(

            Long id,
            String answerText,
            Boolean isCorrect,
            Integer sortOrder

    ) {
    }
}