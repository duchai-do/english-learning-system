package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.*;
import com.englishlearning.backend.service.StudyHistoryService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/me/study-history")
public class StudyHistoryController {

    private final StudyHistoryService historyService;

    public StudyHistoryController(
            StudyHistoryService historyService
    ) {
        this.historyService = historyService;
    }

    // Ghi nhan hoat dong
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudyHistoryResponse recordActivity(

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            StudyHistoryRequest request

    ) {

        return historyService.recordActivity(
                jwt.getSubject(),
                request
        );
    }

    // Lay lich su hoc tap
    @GetMapping
    public List<StudyHistoryResponse> getHistory(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return historyService.getHistory(
                jwt.getSubject()
        );
    }

    // Thong ke thoi gian hoc
    @GetMapping("/summary")
    public StudySummaryResponse getSummary(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return historyService.getSummary(
                jwt.getSubject()
        );
    }
}