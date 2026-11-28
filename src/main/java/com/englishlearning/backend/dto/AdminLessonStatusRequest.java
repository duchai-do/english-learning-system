package com.englishlearning.backend.dto;

import jakarta.validation.constraints.NotNull;

public record AdminLessonStatusRequest(

        @NotNull
        Boolean status

) {
}