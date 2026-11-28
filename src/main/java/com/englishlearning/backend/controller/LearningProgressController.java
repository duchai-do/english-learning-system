package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.LearningProgressRequest;
import com.englishlearning.backend.dto.LearningProgressResponse;
import com.englishlearning.backend.service.LearningProgressService;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/me/progress")
public class LearningProgressController {

    private final LearningProgressService progressService;

    public LearningProgressController(
            LearningProgressService progressService
    ) {
        this.progressService = progressService;
    }

    @GetMapping
    public List<LearningProgressResponse> getAllProgress(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return progressService.getAllProgress(
                jwt.getSubject()
        );
    }

    @GetMapping("/lessons/{lessonId}")
    public LearningProgressResponse getLessonProgress(

            @PathVariable("lessonId") Long lessonId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return progressService.getLessonProgress(
                lessonId,
                jwt.getSubject()
        );
    }

    @PutMapping("/lessons/{lessonId}")
    public LearningProgressResponse updateProgress(

            @PathVariable("lessonId") Long lessonId,

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            LearningProgressRequest request

    ) {

        return progressService.updateProgress(
                lessonId,
                jwt.getSubject(),
                request
        );
    }
}