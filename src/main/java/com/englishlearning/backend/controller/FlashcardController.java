package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.FlashcardResponse;
import com.englishlearning.backend.dto.FlashcardReviewRequest;
import com.englishlearning.backend.service.FlashcardService;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/me/flashcards")
public class FlashcardController {

    private final FlashcardService flashcardService;

    public FlashcardController(
            FlashcardService flashcardService
    ) {
        this.flashcardService = flashcardService;
    }

    // Lay danh sach Flashcard
    @GetMapping("/lessons/{lessonId}")
    public List<FlashcardResponse> getFlashcards(

            @PathVariable("lessonId") Long lessonId,

            @RequestParam(
                    name = "dueOnly",
                    defaultValue = "false"
            )
            boolean dueOnly,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return flashcardService.getFlashcards(
                lessonId,
                jwt.getSubject(),
                dueOnly
        );
    }

    // Cap nhat ket qua on tap
    @PostMapping("/{vocabularyId}/review")
    public FlashcardResponse reviewFlashcard(

            @PathVariable("vocabularyId")
            Long vocabularyId,

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            FlashcardReviewRequest request

    ) {

        return flashcardService.reviewFlashcard(
                vocabularyId,
                jwt.getSubject(),
                request
        );
    }
}