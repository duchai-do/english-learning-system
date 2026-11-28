package com.englishlearning.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record AdminQuestionRequest(

        @NotBlank
        @Size(max = 10000)
        String questionText,

        @NotNull
        @Pattern(
                regexp = "MULTIPLE_CHOICE|TRUE_FALSE|LISTENING|IMAGE_CHOICE"
        )
        String questionType,

        @Size(max = 500)
        String imageUrl,

        @Size(max = 500)
        String audioUrl,

        @Size(max = 10000)
        String explanation,

        @NotNull
        @Min(1)
        Integer points,

        @NotNull
        @Min(0)
        Integer sortOrder,

        @NotNull
        @Size(min = 2, max = 10)
        List<@NotNull @Valid AnswerItem> answers

) {

    public record AnswerItem(

            @NotBlank
            @Size(max = 10000)
            String answerText,

            @NotNull
            Boolean isCorrect,

            @NotNull
            @Min(0)
            Integer sortOrder

    ) {
    }
}