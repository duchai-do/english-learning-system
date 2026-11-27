package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.QuestionResponse;
import com.englishlearning.backend.service.QuestionService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes/{quizId}/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(
            QuestionService questionService
    ) {
        this.questionService = questionService;
    }

    @GetMapping
    public List<QuestionResponse> getQuestionsByQuiz(
            @PathVariable("quizId") Long quizId
    ) {
        return questionService.getQuestionsByQuiz(quizId);
    }
}