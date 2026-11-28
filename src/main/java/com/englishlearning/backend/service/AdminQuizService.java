package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.*;
import com.englishlearning.backend.entity.*;
import com.englishlearning.backend.repository.*;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminQuizService {

    private final QuizRepository quizRepository;
    private final LessonRepository lessonRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final AdminAccessService adminAccessService;

    public AdminQuizService(
            QuizRepository quizRepository,
            LessonRepository lessonRepository,
            QuestionRepository questionRepository,
            AnswerRepository answerRepository,
            AdminAccessService adminAccessService
    ) {
        this.quizRepository = quizRepository;
        this.lessonRepository = lessonRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.adminAccessService = adminAccessService;
    }

    // Lay danh sach bai kiem tra
    @Transactional(readOnly = true)
    public List<AdminQuizResponse> getAllQuizzes(
            Long lessonId,
            String username
    ) {

        adminAccessService.validateAdmin(username);

        if (lessonId != null) {
            findLesson(lessonId);
        }

        return quizRepository
                .findAll(
                        Sort.by(
                                Sort.Direction.ASC,
                                "id"
                        )
                )
                .stream()
                .filter(quiz ->
                        lessonId == null
                                || quiz.getLesson().getId()
                                .equals(lessonId)
                )
                .map(this::toResponse)
                .toList();
    }

    // Lay chi tiet bai kiem tra
    @Transactional(readOnly = true)
    public AdminQuizResponse getQuiz(
            Long quizId,
            String username
    ) {

        adminAccessService.validateAdmin(username);

        return toResponse(findQuiz(quizId));
    }

    // Tao bai kiem tra moi
    @Transactional
    public AdminQuizResponse createQuiz(
            String username,
            AdminQuizRequest request
    ) {

        adminAccessService.validateAdmin(username);

        // Bai kiem tra moi chua co cau hoi
        if (Boolean.TRUE.equals(request.status())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Create quiz as inactive first"
            );
        }

        Quiz quiz = new Quiz();

        applyRequest(quiz, request);

        return toResponse(
                quizRepository.saveAndFlush(quiz)
        );
    }

    // Chinh sua bai kiem tra
    @Transactional
    public AdminQuizResponse updateQuiz(
            Long quizId,
            String username,
            AdminQuizRequest request
    ) {

        adminAccessService.validateAdmin(username);

        Quiz quiz = findQuiz(quizId);

        // Khong chuyen Quiz sang bai hoc khac
        if (!quiz.getLesson().getId()
                .equals(request.lessonId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot move quiz to another lesson"
            );
        }

        if (Boolean.TRUE.equals(request.status())) {
            validateQuizQuestions(quizId);
        }

        applyRequest(quiz, request);

        return toResponse(
                quizRepository.saveAndFlush(quiz)
        );
    }

    // An hoac hien bai kiem tra
    @Transactional
    public AdminQuizResponse updateStatus(
            Long quizId,
            String username,
            AdminQuizStatusRequest request
    ) {

        adminAccessService.validateAdmin(username);

        Quiz quiz = findQuiz(quizId);

        if (Boolean.TRUE.equals(request.status())) {
            validateQuizQuestions(quizId);
        }

        quiz.setStatus(request.status());

        return toResponse(
                quizRepository.saveAndFlush(quiz)
        );
    }

    // Kiem tra cau hoi truoc khi hien Quiz
    private void validateQuizQuestions(Long quizId) {

        List<Question> questions =
                questionRepository
                        .findByQuiz_IdOrderBySortOrderAscIdAsc(
                                quizId
                        );

        if (questions.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Quiz has no questions"
            );
        }

        List<Long> questionIds = questions.stream()
                .map(Question::getId)
                .toList();

        Map<Long, List<Answer>> answersByQuestion =
                answerRepository
                        .findByQuestion_IdInOrderBySortOrderAscIdAsc(
                                questionIds
                        )
                        .stream()
                        .collect(Collectors.groupingBy(
                                answer ->
                                        answer.getQuestion().getId()
                        ));

        for (Question question : questions) {

            List<Answer> answers =
                    answersByQuestion.getOrDefault(
                            question.getId(),
                            List.of()
                    );

            long correctCount = answers.stream()
                    .filter(answer ->
                            Boolean.TRUE.equals(
                                    answer.getIsCorrect()
                            )
                    )
                    .count();

            if (answers.size() < 2
                    || correctCount != 1) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Invalid answers for question "
                                + question.getId()
                );
            }
        }
    }

    // Tim bai kiem tra theo ID
    private Quiz findQuiz(Long quizId) {

        return quizRepository.findById(quizId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Quiz not found"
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
            Quiz quiz,
            AdminQuizRequest request
    ) {

        Lesson lesson = findLesson(
                request.lessonId()
        );

        quiz.setLesson(lesson);

        quiz.setTitle(
                request.title().trim()
        );

        quiz.setDescription(
                request.description()
        );

        quiz.setTimeLimit(
                request.timeLimit()
        );

        quiz.setPassingScore(
                request.passingScore()
        );

        quiz.setStatus(
                request.status()
        );
    }

    // Chuyen Entity sang DTO
    private AdminQuizResponse toResponse(Quiz quiz) {

        Lesson lesson = quiz.getLesson();

        return new AdminQuizResponse(

                quiz.getId(),

                lesson.getId(),
                lesson.getTitle(),

                lesson.getTopic().getId(),
                lesson.getTopic().getName(),

                quiz.getTitle(),
                quiz.getDescription(),

                quiz.getTimeLimit(),
                quiz.getPassingScore(),

                quiz.getStatus()
        );
    }
}