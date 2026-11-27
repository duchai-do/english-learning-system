package com.englishlearning.backend.dto;

import jakarta.validation.constraints.*;

public record LoginRequest(

        @NotBlank(message = "Username is required")
        @Size(max = 50)
        String username,

        @NotBlank(message = "Password is required")
        @Size(max = 72)
        String password

) {
}