package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.QuizResponse;
import com.englishlearning.backend.entity.Quiz;
import com.englishlearning.backend.repository.QuizRepository;
import com.englishlearning.backend.repository.LessonRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final LessonRepository lessonRepository;

    public QuizService(
            QuizRepository quizRepository,
            LessonRepository lessonRepository
    ) {
        this.quizRepository = quizRepository;
        this.lessonRepository = lessonRepository;
    }

    @Transactional(readOnly = true)
    public List<QuizResponse> getQuizzesByLesson(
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

        return quizRepository
                .findByLesson_IdAndStatusTrueOrderByIdAsc(
                        lessonId
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private QuizResponse toResponse(Quiz quiz) {

        return new QuizResponse(
                quiz.getId(),
                quiz.getLesson().getId(),
                quiz.getTitle(),
                quiz.getDescription(),
                quiz.getTimeLimit(),
                quiz.getPassingScore()
        );
    }
}