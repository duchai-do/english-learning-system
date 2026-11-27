package com.englishlearning.backend.dto;

public record VocabularyResponse(
        Long id,
        Long lessonId,
        String word,
        String phonetic,
        String wordType,
        String meaning,
        String exampleSentence,
        String exampleTranslation,
        String audioUrl,
        String imageUrl
) {
}