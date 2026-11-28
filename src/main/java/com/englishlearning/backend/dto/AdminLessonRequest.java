package com.englishlearning.backend.dto;

import jakarta.validation.constraints.*;

public record AdminLessonRequest(

        @NotNull
        @Positive
        Long topicId,

        @NotBlank
        @Size(max = 200)
        String title,

        @Size(max = 10000)
        String description,

        @Size(max = 15000)
        String content,

        @NotNull
        @Pattern(regexp = "A1|A2|B1|B2|C1|C2")
        String level,

        @NotNull
        @Min(0)
        Integer sortOrder,

        @NotNull
        Boolean status

) {
}