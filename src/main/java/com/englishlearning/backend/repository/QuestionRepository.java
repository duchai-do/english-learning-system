package com.englishlearning.backend.repository;

import com.englishlearning.backend.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository
        extends JpaRepository<Question, Long> {

    List<Question>
    findByQuiz_IdOrderBySortOrderAscIdAsc(Long quizId);
}