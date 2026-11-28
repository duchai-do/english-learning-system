package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.*;
import com.englishlearning.backend.entity.Lesson;
import com.englishlearning.backend.entity.Vocabulary;
import com.englishlearning.backend.repository.LessonRepository;
import com.englishlearning.backend.repository.VocabularyRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminVocabularyService {

    private final VocabularyRepository vocabularyRepository;
    private final LessonRepository lessonRepository;
    private final AdminAccessService adminAccessService;

    public AdminVocabularyService(
            VocabularyRepository vocabularyRepository,
            LessonRepository lessonRepository,
            AdminAccessService adminAccessService
    ) {
        this.vocabularyRepository = vocabularyRepository;
        this.lessonRepository = lessonRepository;
        this.adminAccessService = adminAccessService;
    }

    // Lay danh sach tu vung
    @Transactional(readOnly = true)
    public List<AdminVocabularyResponse> getAllVocabularies(
            Long lessonId,
            String username
    ) {

        adminAccessService.validateAdmin(username);

        List<Vocabulary> vocabularies;

        if (lessonId == null) {

            vocabularies = vocabularyRepository.findAll(
                    Sort.by(Sort.Direction.ASC, "id")
            );

        } else {

            findLesson(lessonId);

            vocabularies = vocabularyRepository
                    .findByLesson_IdOrderByIdAsc(lessonId);
        }

        return vocabularies.stream()
                .map(this::toResponse)
                .toList();
    }

    // Lay chi tiet tu vung
    @Transactional(readOnly = true)
    public AdminVocabularyResponse getVocabulary(
            Long vocabularyId,
            String username
    ) {

        adminAccessService.validateAdmin(username);

        return toResponse(
                findVocabulary(vocabularyId)
        );
    }

    // Them tu vung moi
    @Transactional
    public AdminVocabularyResponse createVocabulary(
            String username,
            AdminVocabularyRequest request
    ) {

        adminAccessService.validateAdmin(username);

        Vocabulary vocabulary = new Vocabulary();

        applyRequest(vocabulary, request);

        vocabulary.setCreatedAt(LocalDateTime.now());

        return toResponse(
                vocabularyRepository.saveAndFlush(vocabulary)
        );
    }

    // Chinh sua tu vung
    @Transactional
    public AdminVocabularyResponse updateVocabulary(
            Long vocabularyId,
            String username,
            AdminVocabularyRequest request
    ) {

        adminAccessService.validateAdmin(username);

        Vocabulary vocabulary =
                findVocabulary(vocabularyId);

        // Khong chuyen tu vung sang bai hoc khac
        if (!vocabulary.getLesson().getId()
                .equals(request.lessonId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot move vocabulary to another lesson"
            );
        }

        applyRequest(vocabulary, request);

        return toResponse(
                vocabularyRepository.saveAndFlush(vocabulary)
        );
    }

    // Xoa tu vung
    @Transactional
    public void deleteVocabulary(
            Long vocabularyId,
            String username
    ) {

        adminAccessService.validateAdmin(username);

        Vocabulary vocabulary =
                findVocabulary(vocabularyId);

        try {

            vocabularyRepository.delete(vocabulary);
            vocabularyRepository.flush();

        } catch (DataIntegrityViolationException ex) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete vocabulary because it is in use"
            );
        }
    }

    // Tim tu vung theo ID
    private Vocabulary findVocabulary(
            Long vocabularyId
    ) {

        return vocabularyRepository.findById(vocabularyId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Vocabulary not found"
                        )
                );
    }

    // Tim bai hoc theo ID
    private Lesson findLesson(Long lessonId) {

        return lessonRepository.findById(lessonId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Lesson not found"
                        )
                );
    }

    // Gan du lieu tu Request
    private void applyRequest(
            Vocabulary vocabulary,
            AdminVocabularyRequest request
    ) {

        Lesson lesson = findLesson(
                request.lessonId()
        );

        vocabulary.setLesson(lesson);

        vocabulary.setWord(
                request.word().trim()
        );

        vocabulary.setPhonetic(
                request.phonetic()
        );

        vocabulary.setWordType(
                request.wordType()
        );

        vocabulary.setMeaning(
                request.meaning().trim()
        );

        vocabulary.setExampleSentence(
                request.exampleSentence()
        );

        vocabulary.setExampleTranslation(
                request.exampleTranslation()
        );

        vocabulary.setAudioUrl(
                request.audioUrl()
        );

        vocabulary.setImageUrl(
                request.imageUrl()
        );
    }

    // Chuyen Entity sang DTO
    private AdminVocabularyResponse toResponse(
            Vocabulary vocabulary
    ) {

        Lesson lesson = vocabulary.getLesson();

        return new AdminVocabularyResponse(

                vocabulary.getId(),

                lesson.getId(),
                lesson.getTitle(),

                lesson.getTopic().getId(),
                lesson.getTopic().getName(),

                vocabulary.getWord(),
                vocabulary.getPhonetic(),
                vocabulary.getWordType(),
                vocabulary.getMeaning(),

                vocabulary.getExampleSentence(),
                vocabulary.getExampleTranslation(),

                vocabulary.getAudioUrl(),
                vocabulary.getImageUrl(),

                vocabulary.getCreatedAt()
        );
    }
}