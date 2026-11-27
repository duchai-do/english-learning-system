package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.QuizResponse;
import com.englishlearning.backend.service.QuizService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lessons/{lessonId}/quizzes")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping
    public List<QuizResponse> getQuizzesByLesson(
            @PathVariable("lessonId") Long lessonId
    ) {
        return quizService.getQuizzesByLesson(lessonId);
    }
}