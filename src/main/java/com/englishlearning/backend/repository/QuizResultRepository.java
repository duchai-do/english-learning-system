package com.englishlearning.backend.repository;

import com.englishlearning.backend.entity.QuizResult;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizResultRepository
        extends JpaRepository<QuizResult, Long> {

    List<QuizResult>
    findByUser_IdOrderBySubmittedAtDescIdDesc(
            Long userId
    );

    List<QuizResult>
    findByUser_IdAndQuiz_IdOrderBySubmittedAtDescIdDesc(
            Long userId,
            Long quizId
    );

    boolean existsByQuiz_Id(Long quizId);
    long countByUser_Id(Long userId);
}