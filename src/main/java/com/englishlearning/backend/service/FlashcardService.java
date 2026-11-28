package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.FlashcardResponse;
import com.englishlearning.backend.dto.FlashcardReviewRequest;

import com.englishlearning.backend.entity.*;
import com.englishlearning.backend.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FlashcardService {

    private final FlashcardProgressRepository progressRepository;
    private final VocabularyRepository vocabularyRepository;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;

    private static final int[] REVIEW_INTERVALS =
            {0, 1, 3, 7, 14, 30};

    public FlashcardService(
            FlashcardProgressRepository progressRepository,
            VocabularyRepository vocabularyRepository,
            UserRepository userRepository,
            LessonRepository lessonRepository
    ) {
        this.progressRepository = progressRepository;
        this.vocabularyRepository = vocabularyRepository;
        this.userRepository = userRepository;
        this.lessonRepository = lessonRepository;
    }

    // Lay danh sach Flashcard theo bai hoc
    @Transactional(readOnly = true)
    public List<FlashcardResponse> getFlashcards(
            Long lessonId,
            String username,
            boolean dueOnly
    ) {

        User user = getActiveUser(username);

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

        List<Vocabulary> vocabularies =
                vocabularyRepository
                        .findByLesson_IdOrderByIdAsc(
                                lessonId
                        );

        Map<Long, FlashcardProgress> progressMap =
                progressRepository
                        .findByUser_IdAndVocabulary_Lesson_Id(
                                user.getId(),
                                lessonId
                        )
                        .stream()
                        .collect(Collectors.toMap(
                                progress ->
                                        progress.getVocabulary()
                                                .getId(),
                                progress -> progress
                        ));

        LocalDateTime now = LocalDateTime.now();

        return vocabularies.stream()
                .map(vocabulary ->
                        toResponse(
                                vocabulary,
                                progressMap.get(
                                        vocabulary.getId()
                                ),
                                now
                        ))
                .filter(response ->
                        !dueOnly || response.dueForReview()
                )
                .toList();
    }

    // Cap nhat ket qua on tap
    @Transactional
    public FlashcardResponse reviewFlashcard(
            Long vocabularyId,
            String username,
            FlashcardReviewRequest request
    ) {

        User user = getActiveUser(username);

        Vocabulary vocabulary =
                vocabularyRepository.findById(vocabularyId)
                        .filter(item ->
                                Boolean.TRUE.equals(
                                        item.getLesson().getStatus()
                                )
                                        && Boolean.TRUE.equals(
                                        item.getLesson()
                                                .getTopic()
                                                .getStatus()
                                ))
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Vocabulary not found"
                                )
                        );

        FlashcardProgress progress =
                progressRepository
                        .findByUser_IdAndVocabulary_Id(
                                user.getId(),
                                vocabularyId
                        )
                        .orElseGet(() -> {

                            FlashcardProgress newProgress =
                                    new FlashcardProgress();

                            newProgress.setUser(user);
                            newProgress.setVocabulary(vocabulary);

                            return newProgress;
                        });

        LocalDateTime now = LocalDateTime.now();

        progress.setReviewCount(
                progress.getReviewCount() + 1
        );

        int masteryLevel = progress.getMasteryLevel();

        if (Boolean.TRUE.equals(request.remembered())) {

            // Da nho tu vung
            masteryLevel = Math.min(
                    masteryLevel + 1,
                    5
            );

            progress.setCorrectCount(
                    progress.getCorrectCount() + 1
            );

            int intervalDays =
                    REVIEW_INTERVALS[masteryLevel];

            progress.setIntervalDays(intervalDays);

            progress.setNextReviewAt(
                    now.plusDays(intervalDays)
            );

        } else {

            // Chua nho tu vung
            masteryLevel = Math.max(
                    masteryLevel - 1,
                    0
            );

            progress.setIntervalDays(0);

            progress.setNextReviewAt(
                    now.plusMinutes(10)
            );
        }

        progress.setMasteryLevel(masteryLevel);
        progress.setLastReviewedAt(now);

        FlashcardProgress savedProgress =
                progressRepository.save(progress);

        return toResponse(
                vocabulary,
                savedProgress,
                now
        );
    }

    // Kiem tra tai khoan
    private User getActiveUser(String username) {

        return userRepository.findByUsername(username)
                .filter(user ->
                        Boolean.TRUE.equals(user.getStatus())
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Account unavailable"
                        )
                );
    }

    // Chuyen Entity sang DTO
    private FlashcardResponse toResponse(
            Vocabulary vocabulary,
            FlashcardProgress progress,
            LocalDateTime now
    ) {

        LocalDateTime nextReviewAt =
                progress == null
                        ? null
                        : progress.getNextReviewAt();

        boolean dueForReview =
                nextReviewAt == null
                        || !nextReviewAt.isAfter(now);

        return new FlashcardResponse(

                vocabulary.getId(),
                vocabulary.getLesson().getId(),

                vocabulary.getWord(),
                vocabulary.getPhonetic(),
                vocabulary.getWordType(),
                vocabulary.getMeaning(),

                vocabulary.getExampleSentence(),
                vocabulary.getExampleTranslation(),

                vocabulary.getAudioUrl(),
                vocabulary.getImageUrl(),

                progress == null
                        ? 0 : progress.getMasteryLevel(),

                progress == null
                        ? 0 : progress.getReviewCount(),

                progress == null
                        ? 0 : progress.getCorrectCount(),

                progress == null
                        ? 0 : progress.getIntervalDays(),

                progress == null
                        ? null : progress.getLastReviewedAt(),

                nextReviewAt,
                dueForReview
        );
    }
}