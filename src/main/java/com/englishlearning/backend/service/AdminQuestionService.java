package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.*;
import com.englishlearning.backend.entity.*;
import com.englishlearning.backend.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminQuestionService {

    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final QuizRepository quizRepository;
    private final QuizResultRepository quizResultRepository;
    private final AdminAccessService adminAccessService;

    public AdminQuestionService(
            QuestionRepository questionRepository,
            AnswerRepository answerRepository,
            QuizRepository quizRepository,
            QuizResultRepository quizResultRepository,
            AdminAccessService adminAccessService
    ) {
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.quizRepository = quizRepository;
        this.quizResultRepository = quizResultRepository;
        this.adminAccessService = adminAccessService;
    }

    // Lay danh sach cau hoi
    @Transactional(readOnly = true)
    public List<AdminQuestionResponse> getAllQuestions(
            Long quizId,
            String username
    ) {

        adminAccessService.validateAdmin(username);

        findQuiz(quizId);

        return questionRepository
                .findByQuiz_IdOrderBySortOrderAscIdAsc(
                        quizId
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Lay chi tiet cau hoi
    @Transactional(readOnly = true)
    public AdminQuestionResponse getQuestion(
            Long questionId,
            String username
    ) {

        adminAccessService.validateAdmin(username);

        return toResponse(findQuestion(questionId));
    }

    // Them cau hoi va dap an
    @Transactional
    public AdminQuestionResponse createQuestion(
            Long quizId,
            String username,
            AdminQuestionRequest request
    ) {

        adminAccessService.validateAdmin(username);

        Quiz quiz = findQuiz(quizId);

        validateEditableQuiz(quiz);
        validateRequest(request);

        Question question = new Question();

        question.setQuiz(quiz);

        applyRequest(question, request);

        Question savedQuestion =
                questionRepository.saveAndFlush(question);

        saveAnswers(savedQuestion, request);

        return toResponse(savedQuestion);
    }

    // Chinh sua cau hoi va dap an
    @Transactional
    public AdminQuestionResponse updateQuestion(
            Long questionId,
            String username,
            AdminQuestionRequest request
    ) {

        adminAccessService.validateAdmin(username);

        Question question = findQuestion(questionId);

        validateEditableQuiz(question.getQuiz());
        validateRequest(request);

        applyRequest(question, request);

        questionRepository.saveAndFlush(question);

        // Xoa dap an cu cua cau hoi
        List<Answer> oldAnswers =
                findAnswers(questionId);

        answerRepository.deleteAll(oldAnswers);
        answerRepository.flush();

        // Tao lai danh sach dap an moi
        saveAnswers(question, request);

        return toResponse(question);
    }

    // Xoa cau hoi va dap an
    @Transactional
    public void deleteQuestion(
            Long questionId,
            String username
    ) {

        adminAccessService.validateAdmin(username);

        Question question = findQuestion(questionId);

        validateEditableQuiz(question.getQuiz());

        answerRepository.deleteAll(
                findAnswers(questionId)
        );

        answerRepository.flush();

        questionRepository.delete(question);
        questionRepository.flush();
    }

    // Kiem tra Quiz co duoc chinh sua khong
    private void validateEditableQuiz(Quiz quiz) {

        if (Boolean.TRUE.equals(quiz.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Disable quiz before editing questions"
            );
        }

        if (quizResultRepository
                .existsByQuiz_Id(quiz.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot edit questions of a quiz with results"
            );
        }
    }

    // Kiem tra du lieu cau hoi
    private void validateRequest(
            AdminQuestionRequest request
    ) {

        long correctCount = request.answers()
                .stream()
                .filter(answer ->
                        Boolean.TRUE.equals(
                                answer.isCorrect()
                        )
                )
                .count();

        if (correctCount != 1) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Question must have exactly one correct answer"
            );
        }

        if ("TRUE_FALSE".equals(
                request.questionType()
        ) && request.answers().size() != 2) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "True or false question must have two answers"
            );
        }

        if ("LISTENING".equals(
                request.questionType()
        ) && (request.audioUrl() == null
                || request.audioUrl().isBlank())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Listening question requires audioUrl"
            );
        }

        if ("IMAGE_CHOICE".equals(
                request.questionType()
        ) && (request.imageUrl() == null
                || request.imageUrl().isBlank())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Image question requires imageUrl"
            );
        }
    }

    // Gan du lieu cau hoi
    private void applyRequest(
            Question question,
            AdminQuestionRequest request
    ) {

        question.setQuestionText(
                request.questionText().trim()
        );

        question.setQuestionType(
                request.questionType()
        );

        question.setImageUrl(
                request.imageUrl()
        );

        question.setAudioUrl(
                request.audioUrl()
        );

        question.setExplanation(
                request.explanation()
        );

        question.setPoints(
                request.points()
        );

        question.setSortOrder(
                request.sortOrder()
        );
    }

    // Luu danh sach dap an
    private void saveAnswers(
            Question question,
            AdminQuestionRequest request
    ) {

        List<Answer> answers = new ArrayList<>();

        for (AdminQuestionRequest.AnswerItem item
                : request.answers()) {

            Answer answer = new Answer();

            answer.setQuestion(question);

            answer.setAnswerText(
                    item.answerText().trim()
            );

            answer.setIsCorrect(
                    item.isCorrect()
            );

            answer.setSortOrder(
                    item.sortOrder()
            );

            answers.add(answer);
        }

        answerRepository.saveAllAndFlush(answers);
    }

    // Tim Quiz theo ID
    private Quiz findQuiz(Long quizId) {

        return quizRepository.findById(quizId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Quiz not found"
                        )
                );
    }

    // Tim cau hoi theo ID
    private Question findQuestion(Long questionId) {

        return questionRepository.findById(questionId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Question not found"
                        )
                );
    }

    // Tim dap an cua cau hoi
    private List<Answer> findAnswers(
            Long questionId
    ) {

        return answerRepository
                .findByQuestion_IdInOrderBySortOrderAscIdAsc(
                        List.of(questionId)
                );
    }

    // Chuyen Entity sang DTO
    private AdminQuestionResponse toResponse(
            Question question
    ) {

        List<AdminQuestionResponse.AnswerItem> answers =
                findAnswers(question.getId())
                        .stream()
                        .map(answer ->
                                new AdminQuestionResponse.AnswerItem(
                                        answer.getId(),
                                        answer.getAnswerText(),
                                        answer.getIsCorrect(),
                                        answer.getSortOrder()
                                )
                        )
                        .toList();

        return new AdminQuestionResponse(

                question.getId(),
                question.getQuiz().getId(),
                question.getQuiz().getTitle(),

                question.getQuestionText(),
                question.getQuestionType(),

                question.getImageUrl(),
                question.getAudioUrl(),
                question.getExplanation(),

                question.getPoints(),
                question.getSortOrder(),

                answers
        );
    }
}