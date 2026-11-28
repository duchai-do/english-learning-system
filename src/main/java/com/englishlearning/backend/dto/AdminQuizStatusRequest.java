package com.englishlearning.backend.dto;

import jakarta.validation.constraints.NotNull;

public record AdminQuizStatusRequest(

        @NotNull
        Boolean status

) {
}