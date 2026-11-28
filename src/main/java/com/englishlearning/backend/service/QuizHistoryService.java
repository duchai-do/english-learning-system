package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.QuizHistoryResponse;
import com.englishlearning.backend.dto.QuizResultDetailResponse;

import com.englishlearning.backend.entity.*;
import com.englishlearning.backend.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class QuizHistoryService {

    private final UserRepository userRepository;
    private final QuizResultRepository quizResultRepository;
    private final QuizResultDetailRepository quizResultDetailRepository;
    private final AnswerRepository answerRepository;

    public QuizHistoryService(
            UserRepository userRepository,
            QuizResultRepository quizResultRepository,
            QuizResultDetailRepository quizResultDetailRepository,
            AnswerRepository answerRepository
    ) {
        this.userRepository = userRepository;
        this.quizResultRepository = quizResultRepository;
        this.quizResultDetailRepository = quizResultDetailRepository;
        this.answerRepository = answerRepository;
    }

    // Lay lich su lam bai cua nguoi dung
    @Transactional(readOnly = true)
    public List<QuizHistoryResponse> getHistory(
            String username
    ) {

        User user = getActiveUser(username);

        return quizResultRepository
                .findByUser_IdOrderBySubmittedAtDescIdDesc(
                        user.getId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Lay ket qua mot lan lam bai
    @Transactional(readOnly = true)
    public QuizHistoryResponse getResult(
            Long resultId,
            String username
    ) {

        QuizResult result = getOwnedResult(
                resultId,
                username
        );

        return toResponse(result);
    }

    // Lay chi tiet tung cau tra loi
    @Transactional(readOnly = true)
    public List<QuizResultDetailResponse> getResultDetails(
            Long resultId,
            String username
    ) {

        QuizResult result = getOwnedResult(
                resultId,
                username
        );

        List<QuizResultDetail> details =
                quizResultDetailRepository
                        .findByQuizResult_IdOrderByIdAsc(
                                result.getId()
                        );

        if (details.isEmpty()) {
            return List.of();
        }

        List<Long> questionIds = details.stream()
                .map(detail ->
                        detail.getQuestion().getId())
                .distinct()
                .toList();

        // Lay dap an dung cua cac cau hoi
        Map<Long, List<Answer>> correctAnswers =
                answerRepository
                        .findByQuestion_IdInOrderBySortOrderAscIdAsc(
                                questionIds
                        )
                        .stream()
                        .filter(answer ->
                                Boolean.TRUE.equals(
                                        answer.getIsCorrect()
                                ))
                        .collect(Collectors.groupingBy(
                                answer ->
                                        answer.getQuestion().getId()
                        ));

        return details.stream()
                .sorted(Comparator.comparingInt(
                        detail ->
                                detail.getQuestion().getSortOrder()
                ))
                .map(detail -> {

                    Question question = detail.getQuestion();

                    Answer selectedAnswer =
                            detail.getSelectedAnswer();

                    List<Answer> correctOptions =
                            correctAnswers.getOrDefault(
                                    question.getId(),
                                    List.of()
                            );

                    Answer correctAnswer =
                            correctOptions.size() == 1
                                    ? correctOptions.get(0)
                                    : null;

                    return new QuizResultDetailResponse(

                            question.getId(),
                            question.getQuestionText(),
                            question.getSortOrder(),

                            selectedAnswer == null
                                    ? null
                                    : selectedAnswer.getId(),

                            selectedAnswer == null
                                    ? null
                                    : selectedAnswer.getAnswerText(),

                            correctAnswer == null
                                    ? null
                                    : correctAnswer.getId(),

                            correctAnswer == null
                                    ? null
                                    : correctAnswer.getAnswerText(),

                            detail.getIsCorrect(),
                            detail.getPointsEarned(),
                            question.getExplanation()
                    );
                })
                .toList();
    }

    // Tim tai khoan dang hoat dong
    private User getActiveUser(String username) {

        return userRepository
                .findByUsername(username)
                .filter(user ->
                        Boolean.TRUE.equals(user.getStatus()))
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Account unavailable"
                        )
                );
    }

    // Kiem tra quyen so huu ket qua
    private QuizResult getOwnedResult(
            Long resultId,
            String username
    ) {

        User user = getActiveUser(username);

        return quizResultRepository
                .findById(resultId)
                .filter(result ->
                        result.getUser().getId()
                                .equals(user.getId()))
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Quiz result not found"
                        )
                );
    }

    // Chuyen Entity sang DTO
    private QuizHistoryResponse toResponse(
            QuizResult result
    ) {

        return new QuizHistoryResponse(

                result.getId(),
                result.getQuiz().getId(),
                result.getQuiz().getTitle(),

                result.getScore(),
                result.getTotalQuestions(),
                result.getCorrectAnswers(),

                result.getDurationSeconds(),
                result.getIsPassed(),

                result.getStartedAt(),
                result.getSubmittedAt()
        );
    }
}