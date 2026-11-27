package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.LessonResponse;
import com.englishlearning.backend.service.LessonService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/topics/{topicId}/lessons")
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping
    public List<LessonResponse> getLessonsByTopic(
            @PathVariable Long topicId
    ) {
        return lessonService.getLessonsByTopic(topicId);
    }
}