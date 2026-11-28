package com.englishlearning.backend.dto;

import jakarta.validation.constraints.*;
import java.time.LocalTime;

public record StudyReminderRequest(

        @NotBlank
        @Size(max = 150)
        String title,

        @NotNull
        LocalTime reminderTime,

        @NotBlank
        @Size(max = 50)
        String timezone,

        @NotNull
        @Min(1)
        @Max(1440)
        Integer dailyGoalMinutes,

        @NotNull
        Boolean isEnabled

) {
}