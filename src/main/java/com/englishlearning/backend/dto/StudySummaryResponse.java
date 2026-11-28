package com.englishlearning.backend.dto;

public record StudySummaryResponse(

        Long totalSessions,
        Long totalStudySeconds,
        Long todayStudySeconds,

        Double totalStudyMinutes,
        Double todayStudyMinutes

) {
}