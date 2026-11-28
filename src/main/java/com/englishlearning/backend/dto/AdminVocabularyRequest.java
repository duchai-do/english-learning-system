package com.englishlearning.backend.dto;

import jakarta.validation.constraints.*;

public record AdminVocabularyRequest(

        @NotNull
        @Positive
        Long lessonId,

        @NotBlank
        @Size(max = 150)
        String word,

        @Size(max = 150)
        String phonetic,

        @Size(max = 50)
        String wordType,

        @NotBlank
        @Size(max = 10000)
        String meaning,

        @Size(max = 10000)
        String exampleSentence,

        @Size(max = 10000)
        String exampleTranslation,

        @Size(max = 500)
        String audioUrl,

        @Size(max = 500)
        String imageUrl

) {
}