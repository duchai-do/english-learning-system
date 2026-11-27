package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.LessonDetailResponse;
import com.englishlearning.backend.service.LessonService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lessons")
public class LessonDetailController {

    private final LessonService lessonService;

    public LessonDetailController(
            LessonService lessonService
    ) {
        this.lessonService = lessonService;
    }

    @GetMapping("/{lessonId}")
    public LessonDetailResponse getLessonDetail(
            @PathVariable("lessonId") Long lessonId
    ) {
        return lessonService.getLessonDetail(lessonId);
    }
}