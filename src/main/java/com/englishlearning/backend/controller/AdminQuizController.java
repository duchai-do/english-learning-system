package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.*;
import com.englishlearning.backend.service.AdminQuizService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/quizzes")
public class AdminQuizController {

    private final AdminQuizService adminQuizService;

    public AdminQuizController(
            AdminQuizService adminQuizService
    ) {
        this.adminQuizService = adminQuizService;
    }

    @GetMapping
    public List<AdminQuizResponse> getAllQuizzes(
            @RequestParam(
                    name = "lessonId",
                    required = false
            ) Long lessonId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return adminQuizService.getAllQuizzes(
                lessonId,
                jwt.getSubject()
        );
    }

    @GetMapping("/{quizId}")
    public AdminQuizResponse getQuiz(
            @PathVariable("quizId") Long quizId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return adminQuizService.getQuiz(
                quizId,
                jwt.getSubject()
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminQuizResponse createQuiz(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AdminQuizRequest request
    ) {
        return adminQuizService.createQuiz(
                jwt.getSubject(),
                request
        );
    }

    @PutMapping("/{quizId}")
    public AdminQuizResponse updateQuiz(
            @PathVariable("quizId") Long quizId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AdminQuizRequest request
    ) {
        return adminQuizService.updateQuiz(
                quizId,
                jwt.getSubject(),
                request
        );
    }

    @PatchMapping("/{quizId}/status")
    public AdminQuizResponse updateStatus(
            @PathVariable("quizId") Long quizId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AdminQuizStatusRequest request
    ) {
        return adminQuizService.updateStatus(
                quizId,
                jwt.getSubject(),
                request
        );
    }
}