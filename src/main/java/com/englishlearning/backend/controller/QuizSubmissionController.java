package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.QuizSubmissionRequest;
import com.englishlearning.backend.dto.QuizSubmissionResponse;
import com.englishlearning.backend.service.QuizSubmissionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/quizzes")
public class QuizSubmissionController {

    private final QuizSubmissionService quizSubmissionService;

    public QuizSubmissionController(
            QuizSubmissionService quizSubmissionService
    ) {
        this.quizSubmissionService =
                quizSubmissionService;
    }

    @PostMapping("/{quizId}/submit")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizSubmissionResponse submitQuiz(

            @PathVariable("quizId") Long quizId,

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            QuizSubmissionRequest request

    ) {

        return quizSubmissionService.submitQuiz(
                quizId,
                jwt.getSubject(),
                request
        );
    }
}