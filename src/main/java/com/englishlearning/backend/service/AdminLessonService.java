package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.*;
import com.englishlearning.backend.entity.Lesson;
import com.englishlearning.backend.entity.Topic;
import com.englishlearning.backend.repository.LessonRepository;
import com.englishlearning.backend.repository.TopicRepository;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminLessonService {

    private final LessonRepository lessonRepository;
    private final TopicRepository topicRepository;
    private final AdminAccessService adminAccessService;

    public AdminLessonService(
            LessonRepository lessonRepository,
            TopicRepository topicRepository,
            AdminAccessService adminAccessService
    ) {
        this.lessonRepository = lessonRepository;
        this.topicRepository = topicRepository;
        this.adminAccessService = adminAccessService;
    }

    // Lay danh sach bai hoc
    @Transactional(readOnly = true)
    public List<AdminLessonResponse> getAllLessons(
            Long topicId,
            String username
    ) {

        adminAccessService.validateAdmin(username);

        if (topicId != null) {
            findTopic(topicId);
        }

        return lessonRepository
                .findAll(
                        Sort.by(
                                Sort.Direction.ASC,
                                "sortOrder", "id"
                        )
                )
                .stream()
                .filter(lesson ->
                        topicId == null
                                || lesson.getTopic()
                                .getId()
                                .equals(topicId)
                )
                .map(this::toResponse)
                .toList();
    }

    // Lay chi tiet bai hoc
    @Transactional(readOnly = true)
    public AdminLessonResponse getLesson(
            Long lessonId,
            String username
    ) {

        adminAccessService.validateAdmin(username);

        return toResponse(findLesson(lessonId));
    }

    // Tao bai hoc moi
    @Transactional
    public AdminLessonResponse createLesson(
            String username,
            AdminLessonRequest request
    ) {

        adminAccessService.validateAdmin(username);

        Lesson lesson = new Lesson();

        applyRequest(lesson, request);

        lesson.setCreatedAt(LocalDateTime.now());

        return toResponse(
                lessonRepository.saveAndFlush(lesson)
        );
    }

    // Chinh sua bai hoc
    @Transactional
    public AdminLessonResponse updateLesson(
            Long lessonId,
            String username,
            AdminLessonRequest request
    ) {

        adminAccessService.validateAdmin(username);

        Lesson lesson = findLesson(lessonId);

        applyRequest(lesson, request);

        return toResponse(
                lessonRepository.saveAndFlush(lesson)
        );
    }

    // An hoac hien bai hoc
    @Transactional
    public AdminLessonResponse updateStatus(
            Long lessonId,
            String username,
            AdminLessonStatusRequest request
    ) {

        adminAccessService.validateAdmin(username);

        Lesson lesson = findLesson(lessonId);

        lesson.setStatus(request.status());

        return toResponse(
                lessonRepository.saveAndFlush(lesson)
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

    // Tim chu de theo ID
    private Topic findTopic(Long topicId) {

        return topicRepository.findById(topicId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Topic not found"
                        )
                );
    }

    // Gan du lieu tu Request
    private void applyRequest(
            Lesson lesson,
            AdminLessonRequest request
    ) {

        Topic topic = findTopic(request.topicId());

        lesson.setTopic(topic);

        lesson.setTitle(
                request.title().trim()
        );

        lesson.setDescription(
                request.description()
        );

        lesson.setContent(
                request.content()
        );

        lesson.setLevel(
                request.level()
        );

        lesson.setSortOrder(
                request.sortOrder()
        );

        lesson.setStatus(
                request.status()
        );
    }

    // Chuyen Entity sang DTO
    private AdminLessonResponse toResponse(
            Lesson lesson
    ) {

        return new AdminLessonResponse(

                lesson.getId(),
                lesson.getTopic().getId(),
                lesson.getTopic().getName(),

                lesson.getTitle(),
                lesson.getDescription(),
                lesson.getContent(),
                lesson.getLevel(),

                lesson.getSortOrder(),
                lesson.getStatus(),

                lesson.getCreatedAt()
        );
    }
}