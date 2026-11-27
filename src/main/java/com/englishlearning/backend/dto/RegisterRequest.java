package com.englishlearning.backend.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(

        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 50)
        @Pattern(
                regexp = "^[a-zA-Z0-9_]+$",
                message = "Username contains invalid characters"
        )
        String username,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        @Size(max = 255)
        String email,

        @NotBlank(message = "Password is required")
        @Size(
                min = 8,
                max = 72,
                message = "Password must contain 8 to 72 characters"
        )
        String password,

        @NotBlank(message = "Full name is required")
        @Size(max = 100)
        String fullName

) {
}