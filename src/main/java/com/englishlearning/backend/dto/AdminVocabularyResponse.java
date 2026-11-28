package com.englishlearning.backend.dto;

import java.time.LocalDateTime;

public record AdminVocabularyResponse(

        Long id,
        Long lessonId,
        String lessonTitle,

        Long topicId,
        String topicName,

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