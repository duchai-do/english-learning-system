package com.englishlearning.backend.dto;

import jakarta.validation.constraints.NotNull;

public record FlashcardReviewRequest(

        @NotNull
        Boolean remembered

) {
}