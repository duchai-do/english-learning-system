package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.VocabularyResponse;
import com.englishlearning.backend.service.VocabularyService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lessons/{lessonId}/vocabularies")
public class VocabularyController {

    private final VocabularyService vocabularyService;

    public VocabularyController(
            VocabularyService vocabularyService
    ) {
        this.vocabularyService = vocabularyService;
    }

    @GetMapping
    public List<VocabularyResponse> getVocabulariesByLesson(
            @PathVariable("lessonId") Long lessonId
    ) {

        return vocabularyService
                .getVocabulariesByLesson(lessonId);
    }
}