package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.*;
import com.englishlearning.backend.service.AdminQuestionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminQuestionController {

    private final AdminQuestionService questionService;

    public AdminQuestionController(
            AdminQuestionService questionService
    ) {
        this.questionService = questionService;
    }

    // Lay danh sach cau hoi cua Quiz
    @GetMapping("/quizzes/{quizId}/questions")
    public List<AdminQuestionResponse> getAllQuestions(

            @PathVariable("quizId") Long quizId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return questionService.getAllQuestions(
                quizId,
                jwt.getSubject()
        );
    }

    // Lay chi tiet cau hoi
    @GetMapping("/questions/{questionId}")
    public AdminQuestionResponse getQuestion(

            @PathVariable("questionId")
            Long questionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return questionService.getQuestion(
                questionId,
                jwt.getSubject()
        );
    }

    // Them cau hoi va dap an
    @PostMapping("/quizzes/{quizId}/questions")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminQuestionResponse createQuestion(

            @PathVariable("quizId") Long quizId,

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            AdminQuestionRequest request

    ) {

        return questionService.createQuestion(
                quizId,
                jwt.getSubject(),
                request
        );
    }

    // Chinh sua cau hoi
    @PutMapping("/questions/{questionId}")
    public AdminQuestionResponse updateQuestion(

            @PathVariable("questionId")
            Long questionId,

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            AdminQuestionRequest request

    ) {

        return questionService.updateQuestion(
                questionId,
                jwt.getSubject(),
                request
        );
    }

    // Xoa cau hoi
    @DeleteMapping("/questions/{questionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteQuestion(

            @PathVariable("questionId")
            Long questionId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        questionService.deleteQuestion(
                questionId,
                jwt.getSubject()
        );
    }
}