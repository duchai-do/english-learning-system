package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.*;
import com.englishlearning.backend.service.AdminLessonService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/lessons")
public class AdminLessonController {

    private final AdminLessonService adminLessonService;

    public AdminLessonController(
            AdminLessonService adminLessonService
    ) {
        this.adminLessonService = adminLessonService;
    }

    // Lay danh sach bai hoc
    @GetMapping
    public List<AdminLessonResponse> getAllLessons(

            @RequestParam(
                    name = "topicId",
                    required = false
            )
            Long topicId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return adminLessonService.getAllLessons(
                topicId,
                jwt.getSubject()
        );
    }

    // Lay chi tiet bai hoc
    @GetMapping("/{lessonId}")
    public AdminLessonResponse getLesson(

            @PathVariable("lessonId") Long lessonId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return adminLessonService.getLesson(
                lessonId,
                jwt.getSubject()
        );
    }

    // Them bai hoc
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminLessonResponse createLesson(

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            AdminLessonRequest request

    ) {

        return adminLessonService.createLesson(
                jwt.getSubject(),
                request
        );
    }

    // Chinh sua bai hoc
    @PutMapping("/{lessonId}")
    public AdminLessonResponse updateLesson(

            @PathVariable("lessonId") Long lessonId,

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            AdminLessonRequest request

    ) {

        return adminLessonService.updateLesson(
                lessonId,
                jwt.getSubject(),
                request
        );
    }

    // An hoac hien bai hoc
    @PatchMapping("/{lessonId}/status")
    public AdminLessonResponse updateStatus(

            @PathVariable("lessonId") Long lessonId,

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            AdminLessonStatusRequest request

    ) {

        return adminLessonService.updateStatus(
                lessonId,
                jwt.getSubject(),
                request
        );
    }
}