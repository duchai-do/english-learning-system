package com.englishlearning.backend.dto;

import java.time.LocalDateTime;

public record FlashcardResponse(

        Long vocabularyId,
        Long lessonId,

        String word,
        String phonetic,
        String wordType,
        String meaning,

        String exampleSentence,
        String exampleTranslation,

        String audioUrl,
        String imageUrl,

        Integer masteryLevel,
        Integer reviewCount,
        Integer correctCount,
        Integer intervalDays,

        LocalDateTime lastReviewedAt,
        LocalDateTime nextReviewAt,

        Boolean dueForReview

) {
}