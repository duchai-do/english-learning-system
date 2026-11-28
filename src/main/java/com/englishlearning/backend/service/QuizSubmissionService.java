package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.QuizSubmissionRequest;
import com.englishlearning.backend.dto.QuizSubmissionResponse;

import com.englishlearning.backend.entity.*;
import com.englishlearning.backend.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class QuizSubmissionService {

    private final UserRepository userRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final QuizResultRepository quizResultRepository;
    private final QuizResultDetailRepository quizResultDetailRepository;

    public QuizSubmissionService(
            UserRepository userRepository,
            QuizRepository quizRepository,
            QuestionRepository questionRepository,
            AnswerRepository answerRepository,
            QuizResultRepository quizResultRepository,
            QuizResultDetailRepository quizResultDetailRepository
    ) {
        this.userRepository = userRepository;
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.quizResultRepository = quizResultRepository;
        this.quizResultDetailRepository = quizResultDetailRepository;
    }

    @Transactional
    public QuizSubmissionResponse submitQuiz(
            Long quizId,
            String username,
            QuizSubmissionRequest request
    ) {

        // 1. Xac dinh nguoi dung dang nhap
        User user = userRepository
                .findByUsername(username)
                .filter(item ->
                        Boolean.TRUE.equals(item.getStatus()))
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Account unavailable"
                        )
                );

        // 2. Kiem tra bai kiem tra
        Quiz quiz = quizRepository.findById(quizId)
                .filter(item ->
                        Boolean.TRUE.equals(item.getStatus())
                                && Boolean.TRUE.equals(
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
                                "Quiz not found"
                        )
                );

        // 3. Lay danh sach cau hoi
        List<Question> questions = questionRepository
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

        Set<Long> validQuestionIds =
                new HashSet<>(questionIds);

        // 4. Lay danh sach dap an
        List<Answer> allAnswers = answerRepository
                .findByQuestion_IdInOrderBySortOrderAscIdAsc(
                        questionIds
                );

        Map<Long, Answer> answerMap = allAnswers
                .stream()
                .collect(Collectors.toMap(
                        Answer::getId,
                        answer -> answer
                ));

        Map<Long, List<Answer>> answersByQuestion =
                allAnswers.stream()
                        .collect(Collectors.groupingBy(
                                answer ->
                                        answer.getQuestion().getId()
                        ));

        // 5. Kiem tra cau hinh dap an dung
        for (Question question : questions) {

            List<Answer> options =
                    answersByQuestion.getOrDefault(
                            question.getId(),
                            List.of()
                    );

            long correctOptionCount = options.stream()
                    .filter(answer ->
                            Boolean.TRUE.equals(
                                    answer.getIsCorrect()
                            ))
                    .count();

            if (correctOptionCount != 1) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Quiz answer configuration is invalid"
                );
            }
        }

        // 6. Kiem tra dap an nguoi dung gui len
        Map<Long, Answer> selectedAnswers =
                new HashMap<>();

        for (QuizSubmissionRequest.AnswerItem item
                : request.answers()) {

            Long questionId = item.questionId();
            Long selectedAnswerId = item.selectedAnswerId();

            // Cau hoi phai thuoc bai kiem tra
            if (!validQuestionIds.contains(questionId)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Question does not belong to this quiz"
                );
            }

            // Khong chap nhan cau hoi trung lap
            if (selectedAnswers.containsKey(questionId)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate question"
                );
            }

            Answer answer = answerMap.get(
                    selectedAnswerId
            );

            // Dap an phai thuoc dung cau hoi
            if (answer == null ||
                    !answer.getQuestion().getId()
                            .equals(questionId)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Answer does not belong to question"
                );
            }

            selectedAnswers.put(questionId, answer);
        }

        // 7. Khoi tao bien cham diem
        long totalPoints = 0;
        long earnedPoints = 0;

        int correctAnswers = 0;
        int incorrectAnswers = 0;
        int unansweredQuestions = 0;

        List<QuizResultDetail> details =
                new ArrayList<>();

        // 8. Cham diem tung cau hoi
        for (Question question : questions) {

            totalPoints += question.getPoints();

            Answer selectedAnswer =
                    selectedAnswers.get(question.getId());

            boolean isCorrect =
                    selectedAnswer != null
                            && Boolean.TRUE.equals(
                            selectedAnswer.getIsCorrect()
                    );

            int pointsEarned = 0;

            if (selectedAnswer == null) {

                unansweredQuestions++;

            } else if (isCorrect) {

                correctAnswers++;
                pointsEarned = question.getPoints();
                earnedPoints += pointsEarned;

            } else {

                incorrectAnswers++;
            }

            QuizResultDetail detail =
                    new QuizResultDetail();

            detail.setQuestion(question);
            detail.setSelectedAnswer(selectedAnswer);
            detail.setIsCorrect(isCorrect);
            detail.setPointsEarned(pointsEarned);

            details.add(detail);
        }

        // 9. Tinh diem theo thang 100
        if (totalPoints <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Quiz points are invalid"
            );
        }

        BigDecimal score = BigDecimal
                .valueOf(earnedPoints)
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        BigDecimal.valueOf(totalPoints),
                        2,
                        RoundingMode.HALF_UP
                );

        // 10. Xac dinh dat hoac khong dat
        boolean passed = score.compareTo(
                quiz.getPassingScore()
        ) >= 0;

        // 11. Xac dinh thoi gian
        LocalDateTime submittedAt =
                LocalDateTime.now()
                        .truncatedTo(ChronoUnit.SECONDS);

        LocalDateTime startedAt = submittedAt
                .minusSeconds(request.durationSeconds());

        // 12. Luu ket qua tong hop
        QuizResult result = new QuizResult();

        result.setUser(user);
        result.setQuiz(quiz);
        result.setScore(score);
        result.setTotalQuestions(questions.size());
        result.setCorrectAnswers(correctAnswers);
        result.setDurationSeconds(
                request.durationSeconds()
        );
        result.setIsPassed(passed);
        result.setStartedAt(startedAt);
        result.setSubmittedAt(submittedAt);

        QuizResult savedResult =
                quizResultRepository.save(result);

        // 13. Gan ket qua tong hop cho tung cau
        for (QuizResultDetail detail : details) {

            detail.setQuizResult(savedResult);
        }

        // 14. Luu chi tiet tung cau
        quizResultDetailRepository.saveAll(details);

        // 15. Tra ve ket qua
        return new QuizSubmissionResponse(

                savedResult.getId(),

                quiz.getId(),
                quiz.getTitle(),

                questions.size(),
                correctAnswers,
                incorrectAnswers,
                unansweredQuestions,

                totalPoints,
                earnedPoints,

                score,
                quiz.getPassingScore(),
                passed,

                request.durationSeconds(),
                submittedAt,

                passed
                        ? "Congratulations! You passed."
                        : "Keep practicing and try again."
        );
    }
}