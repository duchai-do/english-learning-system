package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.LessonResponse;
import com.englishlearning.backend.dto.LessonDetailResponse;
import com.englishlearning.backend.entity.Lesson;
import com.englishlearning.backend.repository.LessonRepository;
import com.englishlearning.backend.repository.TopicRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LessonService {

    private final LessonRepository lessonRepository;
    private final TopicRepository topicRepository;

    public LessonService(
            LessonRepository lessonRepository,
            TopicRepository topicRepository
    ) {
        this.lessonRepository = lessonRepository;
        this.topicRepository = topicRepository;
    }

    // Lay danh sach bai hoc theo chu de
    @Transactional(readOnly = true)
    public List<LessonResponse> getLessonsByTopic(Long topicId) {

        topicRepository.findById(topicId)
                .filter(topic ->
                        Boolean.TRUE.equals(topic.getStatus()))
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Topic not found"
                        )
                );

        return lessonRepository
                .findByTopic_IdAndStatusTrueOrderBySortOrderAscIdAsc(
                        topicId
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Lay chi tiet bai hoc
    @Transactional(readOnly = true)
    public LessonDetailResponse getLessonDetail(Long lessonId) {

        Lesson lesson = lessonRepository.findById(lessonId)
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

        return new LessonDetailResponse(
                lesson.getId(),
                lesson.getTopic().getId(),
                lesson.getTopic().getName(),
                lesson.getTitle(),
                lesson.getDescription(),
                lesson.getContent(),
                lesson.getLevel(),
                lesson.getSortOrder()
        );
    }

    // Chuyen Entity sang DTO
    private LessonResponse toResponse(Lesson lesson) {

        return new LessonResponse(
                lesson.getId(),
                lesson.getTopic().getId(),
                lesson.getTitle(),
                lesson.getDescription(),
                lesson.getLevel(),
                lesson.getSortOrder()
        );
    }
}