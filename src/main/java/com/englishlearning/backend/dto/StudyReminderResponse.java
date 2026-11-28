package com.englishlearning.backend.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;

public record StudyReminderResponse(

        Long reminderId,
        String title,
        LocalTime reminderTime,
        String timezone,
        Integer dailyGoalMinutes,
        Boolean isEnabled,

        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}