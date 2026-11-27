package com.englishlearning.backend.repository;

import com.englishlearning.backend.entity.QuizResultDetail;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizResultDetailRepository
        extends JpaRepository<QuizResultDetail, Long> {

    List<QuizResultDetail>
    findByQuizResult_IdOrderByIdAsc(
            Long quizResultId
    );
}