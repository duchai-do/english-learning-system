package com.englishlearning.backend.dto;

import jakarta.validation.constraints.*;

public record StudyHistoryRequest(

        @Positive
        Long lessonId,

        @NotNull
        @Pattern(
                regexp = "LESSON|VOCABULARY|FLASHCARD|QUIZ|LISTENING|PRONUNCIATION"
        )
        String activityType,

        @NotNull
        @Min(1)
        @Max(86400)
        Integer durationSeconds,

        @NotNull
        @Pattern(regexp = "ANDROID|WEB")
        String platform

) {
}