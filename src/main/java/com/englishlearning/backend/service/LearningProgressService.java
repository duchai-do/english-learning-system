package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.LearningProgressRequest;
import com.englishlearning.backend.dto.LearningProgressResponse;

import com.englishlearning.backend.entity.*;
import com.englishlearning.backend.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LearningProgressService {

    private final LearningProgressRepository progressRepository;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;

    public LearningProgressService(
            LearningProgressRepository progressRepository,
            UserRepository userRepository,
            LessonRepository lessonRepository
    ) {
        this.progressRepository = progressRepository;
        this.userRepository = userRepository;
        this.lessonRepository = lessonRepository;
    }

    // Lay danh sach tien do hoc tap
    @Transactional(readOnly = true)
    public List<LearningProgressResponse> getAllProgress(
            String username
    ) {

        User user = getActiveUser(username);

        return progressRepository
                .findByUser_IdOrderByUpdatedAtDescIdDesc(
                        user.getId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Lay tien do mot bai hoc
    @Transactional(readOnly = true)
    public LearningProgressResponse getLessonProgress(
            Long lessonId,
            String username
    ) {

        User user = getActiveUser(username);
        Lesson lesson = getActiveLesson(lessonId);

        LearningProgress progress = progressRepository
                .findByUser_IdAndLesson_Id(
                        user.getId(),
                        lessonId
                )
                .orElseGet(() -> {

                    LearningProgress newProgress =
                            new LearningProgress();

                    newProgress.setUser(user);
                    newProgress.setLesson(lesson);

                    return newProgress;
                });

        return toResponse(progress);
    }

    // Cap nhat tien do hoc tap
    @Transactional
    public LearningProgressResponse updateProgress(
            Long lessonId,
            String username,
            LearningProgressRequest request
    ) {

        User user = getActiveUser(username);
        Lesson lesson = getActiveLesson(lessonId);

        LearningProgress progress = progressRepository
                .findByUser_IdAndLesson_Id(
                        user.getId(),
                        lessonId
                )
                .orElseGet(() -> {

                    LearningProgress newProgress =
                            new LearningProgress();

                    newProgress.setUser(user);
                    newProgress.setLesson(lesson);

                    return newProgress;
                });

        LocalDateTime now = LocalDateTime.now();

        // Khong de tien do moi thap hon tien do da luu
        BigDecimal newPercent = request
                .progressPercent()
                .max(progress.getProgressPercent());

        progress.setProgressPercent(newPercent);

        if (newPercent.compareTo(BigDecimal.ZERO) == 0) {

            progress.setStatus("NOT_STARTED");
            progress.setStartedAt(null);
            progress.setCompletedAt(null);

        } else if (
                newPercent.compareTo(
                        BigDecimal.valueOf(100)
                ) == 0
        ) {

            progress.setStatus("COMPLETED");

            if (progress.getStartedAt() == null) {
                progress.setStartedAt(now);
            }

            if (progress.getCompletedAt() == null) {
                progress.setCompletedAt(now);
            }

        } else {

            progress.setStatus("IN_PROGRESS");

            if (progress.getStartedAt() == null) {
                progress.setStartedAt(now);
            }

            progress.setCompletedAt(null);
        }

        LearningProgress savedProgress =
                progressRepository.saveAndFlush(progress);

        return toResponse(savedProgress);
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

    // Kiem tra bai hoc
    private Lesson getActiveLesson(Long lessonId) {

        return lessonRepository.findById(lessonId)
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
    }

    // Chuyen Entity sang DTO
    private LearningProgressResponse toResponse(
            LearningProgress progress
    ) {

        Lesson lesson = progress.getLesson();

        return new LearningProgressResponse(

                progress.getId(),

                lesson.getId(),
                lesson.getTitle(),

                lesson.getTopic().getId(),
                lesson.getTopic().getName(),

                progress.getProgressPercent(),
                progress.getStatus(),

                progress.getStartedAt(),
                progress.getCompletedAt(),
                progress.getUpdatedAt()
        );
    }
}