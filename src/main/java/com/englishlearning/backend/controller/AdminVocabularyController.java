package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.*;
import com.englishlearning.backend.service.AdminVocabularyService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/vocabularies")
public class AdminVocabularyController {

    private final AdminVocabularyService vocabularyService;

    public AdminVocabularyController(
            AdminVocabularyService vocabularyService
    ) {
        this.vocabularyService = vocabularyService;
    }

    // Lay danh sach tu vung
    @GetMapping
    public List<AdminVocabularyResponse> getAllVocabularies(

            @RequestParam(
                    name = "lessonId",
                    required = false
            )
            Long lessonId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return vocabularyService.getAllVocabularies(
                lessonId,
                jwt.getSubject()
        );
    }

    // Lay chi tiet tu vung
    @GetMapping("/{vocabularyId}")
    public AdminVocabularyResponse getVocabulary(

            @PathVariable("vocabularyId")
            Long vocabularyId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return vocabularyService.getVocabulary(
                vocabularyId,
                jwt.getSubject()
        );
    }

    // Them tu vung
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminVocabularyResponse createVocabulary(

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            AdminVocabularyRequest request

    ) {

        return vocabularyService.createVocabulary(
                jwt.getSubject(),
                request
        );
    }

    // Chinh sua tu vung
    @PutMapping("/{vocabularyId}")
    public AdminVocabularyResponse updateVocabulary(

            @PathVariable("vocabularyId")
            Long vocabularyId,

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            AdminVocabularyRequest request

    ) {

        return vocabularyService.updateVocabulary(
                vocabularyId,
                jwt.getSubject(),
                request
        );
    }

    // Xoa tu vung
    @DeleteMapping("/{vocabularyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVocabulary(

            @PathVariable("vocabularyId")
            Long vocabularyId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        vocabularyService.deleteVocabulary(
                vocabularyId,
                jwt.getSubject()
        );
    }
}