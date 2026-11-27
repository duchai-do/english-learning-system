package com.englishlearning.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record QuizSubmissionRequest(

        @NotNull
        @Min(0)
        @Max(86400)
        Integer durationSeconds,

        @NotNull
        @Size(max = 500)
        List<@NotNull @Valid AnswerItem> answers

) {

    public record AnswerItem(

            @NotNull
            @Positive
            Long questionId,

            @NotNull
            @Positive
            Long selectedAnswerId

    ) {
    }
}