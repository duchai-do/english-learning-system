package com.englishlearning.backend.dto;

import jakarta.validation.constraints.NotNull;

public record AdminTopicStatusRequest(

        @NotNull
        Boolean status

) {
}