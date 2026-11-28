package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.QuizHistoryResponse;
import com.englishlearning.backend.dto.QuizResultDetailResponse;
import com.englishlearning.backend.service.QuizHistoryService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class QuizHistoryController {

    private final QuizHistoryService quizHistoryService;

    public QuizHistoryController(
            QuizHistoryService quizHistoryService
    ) {
        this.quizHistoryService = quizHistoryService;
    }

    @GetMapping("/users/me/quiz-results")
    public List<QuizHistoryResponse> getHistory(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return quizHistoryService.getHistory(
                jwt.getSubject()
        );
    }

    @GetMapping("/quiz-results/{resultId}")
    public QuizHistoryResponse getResult(

            @PathVariable("resultId") Long resultId,

            @AuthenticationPrincipal Jwt jwt
    ) {

        return quizHistoryService.getResult(
                resultId,
                jwt.getSubject()
        );
    }

    @GetMapping("/quiz-results/{resultId}/details")
    public List<QuizResultDetailResponse> getResultDetails(

            @PathVariable("resultId") Long resultId,

            @AuthenticationPrincipal Jwt jwt
    ) {

        return quizHistoryService.getResultDetails(
                resultId,
                jwt.getSubject()
        );
    }
}