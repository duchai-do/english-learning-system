package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.VocabularyResponse;
import com.englishlearning.backend.entity.Vocabulary;
import com.englishlearning.backend.repository.LessonRepository;
import com.englishlearning.backend.repository.VocabularyRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class VocabularyService {

    private final VocabularyRepository vocabularyRepository;
    private final LessonRepository lessonRepository;

    public VocabularyService(
            VocabularyRepository vocabularyRepository,
            LessonRepository lessonRepository
    ) {
        this.vocabularyRepository = vocabularyRepository;
        this.lessonRepository = lessonRepository;
    }

    @Transactional(readOnly = true)
    public List<VocabularyResponse> getVocabulariesByLesson(
            Long lessonId
    ) {

        lessonRepository.findById(lessonId)
                .filter(lesson ->
                        Boolean.TRUE.equals(lesson.getStatus())
                                && Boolean.TRUE.equals(
                                lesson.getTopic().getStatus()
                        ))
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Lesson not found"
                        )
                );

        return vocabularyRepository
                .findByLesson_IdOrderByIdAsc(lessonId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private VocabularyResponse toResponse(
            Vocabulary vocabulary
    ) {

        return new VocabularyResponse(
                vocabulary.getId(),
                vocabulary.getLesson().getId(),
                vocabulary.getWord(),
                vocabulary.getPhonetic(),
                vocabulary.getWordType(),
                vocabulary.getMeaning(),
                vocabulary.getExampleSentence(),
                vocabulary.getExampleTranslation(),
                vocabulary.getAudioUrl(),
                vocabulary.getImageUrl()
        );
    }
}