package com.englishlearning.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record AdminQuizRequest(

        @NotNull
        @Positive
        Long lessonId,

        @NotBlank
        @Size(max = 200)
        String title,

        @Size(max = 10000)
        String description,

        @NotNull
        @Min(1)
        @Max(86400)
        Integer timeLimit,

        @NotNull
        @DecimalMin("0.00")
        @DecimalMax("100.00")
        @Digits(integer = 3, fraction = 2)
        BigDecimal passingScore,

        @NotNull
        Boolean status

) {
}