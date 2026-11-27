package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.AnswerResponse;
import com.englishlearning.backend.dto.QuestionResponse;
import com.englishlearning.backend.entity.Answer;
import com.englishlearning.backend.entity.Question;
import com.englishlearning.backend.repository.AnswerRepository;
import com.englishlearning.backend.repository.QuestionRepository;
import com.englishlearning.backend.repository.QuizRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final QuizRepository quizRepository;

    public QuestionService(
            QuestionRepository questionRepository,
            AnswerRepository answerRepository,
            QuizRepository quizRepository
    ) {
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.quizRepository = quizRepository;
    }

    @Transactional(readOnly = true)
    public List<QuestionResponse> getQuestionsByQuiz(
            Long quizId
    ) {

        // Kiem tra bai kiem tra con hoat dong
        quizRepository.findById(quizId)
                .filter(quiz ->
                        Boolean.TRUE.equals(quiz.getStatus())
                                && Boolean.TRUE.equals(
                                quiz.getLesson().getStatus()
                        )
                                && Boolean.TRUE.equals(
                                quiz.getLesson()
                                        .getTopic()
                                        .getStatus()
                        ))
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Quiz not found"
                        )
                );

        // Lay danh sach cau hoi
        List<Question> questions = questionRepository
                .findByQuiz_IdOrderBySortOrderAscIdAsc(quizId);

        if (questions.isEmpty()) {
            return List.of();
        }

        // Lay danh sach ID cau hoi
        List<Long> questionIds = questions.stream()
                .map(Question::getId)
                .toList();

        // Lay tat ca dap an trong mot truy van
        List<Answer> answers = answerRepository
                .findByQuestion_IdInOrderBySortOrderAscIdAsc(
                        questionIds
                );

        // Nhom dap an theo ID cau hoi
        Map<Long, List<Answer>> answersByQuestion =
                answers.stream()
                        .collect(Collectors.groupingBy(
                                answer ->
                                        answer.getQuestion().getId()
                        ));

        // Chuyen Entity sang DTO
        return questions.stream()
                .map(question -> {

                    List<AnswerResponse> answerResponses =
                            answersByQuestion
                                    .getOrDefault(
                                            question.getId(),
                                            List.of()
                                    )
                                    .stream()
                                    .map(answer ->
                                            new AnswerResponse(
                                                    answer.getId(),
                                                    answer.getAnswerText(),
                                                    answer.getSortOrder()
                                            ))
                                    .toList();

                    return new QuestionResponse(
                            question.getId(),
                            quizId,
                            question.getQuestionText(),
                            question.getQuestionType(),
                            question.getImageUrl(),
                            question.getAudioUrl(),
                            question.getPoints(),
                            question.getSortOrder(),
                            answerResponses
                    );
                })
                .toList();
    }
}