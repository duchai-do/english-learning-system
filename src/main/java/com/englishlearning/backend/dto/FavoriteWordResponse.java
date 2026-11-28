package com.englishlearning.backend.dto;

import java.time.LocalDateTime;

public record FavoriteWordResponse(

        Long favoriteId,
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

        LocalDateTime createdAt

) {
}