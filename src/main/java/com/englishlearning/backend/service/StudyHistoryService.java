package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.*;
import com.englishlearning.backend.entity.*;
import com.englishlearning.backend.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class StudyHistoryService {

    private final StudyHistoryRepository historyRepository;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;

    public StudyHistoryService(
            StudyHistoryRepository historyRepository,
            UserRepository userRepository,
            LessonRepository lessonRepository
    ) {
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
        this.lessonRepository = lessonRepository;
    }

    // Ghi nhan hoat dong hoc tap
    @Transactional
    public StudyHistoryResponse recordActivity(
            String username,
            StudyHistoryRequest request
    ) {

        User user = getActiveUser(username);

        Lesson lesson = null;

        if (request.lessonId() != null) {

            lesson = lessonRepository
                    .findById(request.lessonId())
                    .filter(item ->
                            Boolean.TRUE.equals(item.getStatus())
                                    && Boolean.TRUE.equals(
                                    item.getTopic().getStatus()
                            ))
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Lesson not found"
                            )
                    );
        }

        LocalDateTime endedAt = LocalDateTime.now()
                .truncatedTo(ChronoUnit.SECONDS);

        LocalDateTime startedAt = endedAt.minusSeconds(
                request.durationSeconds()
        );

        StudyHistory history = new StudyHistory(

                user,
                lesson,
                request.activityType(),
                request.durationSeconds(),
                request.platform(),
                startedAt,
                endedAt
        );

        StudyHistory savedHistory =
                historyRepository.save(history);

        return toResponse(savedHistory);
    }

    // Lay lich su hoc tap
    @Transactional(readOnly = true)
    public List<StudyHistoryResponse> getHistory(
            String username
    ) {

        User user = getActiveUser(username);

        return historyRepository
                .findByUser_IdOrderByStartedAtDescIdDesc(
                        user.getId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Thong ke thoi gian hoc tap
    @Transactional(readOnly = true)
    public StudySummaryResponse getSummary(
            String username
    ) {

        User user = getActiveUser(username);

        Long userId = user.getId();

        LocalDateTime startOfToday =
                LocalDate.now().atStartOfDay();

        LocalDateTime startOfTomorrow =
                startOfToday.plusDays(1);

        long totalSessions =
                historyRepository.countByUser_Id(userId);

        long totalSeconds =
                historyRepository.sumTotalDuration(userId);

        long todaySeconds =
                historyRepository.sumDailyDuration(
                        userId,
                        startOfToday,
                        startOfTomorrow
                );

        return new StudySummaryResponse(

                totalSessions,
                totalSeconds,
                todaySeconds,

                totalSeconds / 60.0,
                todaySeconds / 60.0
        );
    }

    // Kiem tra tai khoan dang hoat dong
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
    private StudyHistoryResponse toResponse(
            StudyHistory history
    ) {

        Lesson lesson = history.getLesson();

        return new StudyHistoryResponse(

                history.getId(),

                lesson == null ? null : lesson.getId(),

                lesson == null ? null : lesson.getTitle(),

                history.getActivityType(),
                history.getDurationSeconds(),
                history.getPlatform(),

                history.getStartedAt(),
                history.getEndedAt()
        );
    }
}