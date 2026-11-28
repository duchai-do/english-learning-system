package com.englishlearning.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record LearningProgressRequest(

        @NotNull
        @DecimalMin("0.00")
        @DecimalMax("100.00")
        @Digits(integer = 3, fraction = 2)
        BigDecimal progressPercent

) {
}