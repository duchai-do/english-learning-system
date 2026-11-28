package com.englishlearning.backend.dto;

import java.time.LocalDateTime;

public record StudyHistoryResponse(

        Long historyId,
        Long lessonId,
        String lessonTitle,

        String activityType,
        Integer durationSeconds,
        String platform,

        LocalDateTime startedAt,
        LocalDateTime endedAt

) {
}