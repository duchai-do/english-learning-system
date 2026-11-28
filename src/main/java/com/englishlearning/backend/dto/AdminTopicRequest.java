package com.englishlearning.backend.dto;

import jakarta.validation.constraints.*;

public record AdminTopicRequest(

        @NotBlank
        @Size(max = 100)
        String name,

        @Size(max = 10000)
        String description,

        @Size(max = 500)
        String imageUrl,

        @NotNull
        @Min(0)
        Integer sortOrder,

        @NotNull
        Boolean status

) {
}