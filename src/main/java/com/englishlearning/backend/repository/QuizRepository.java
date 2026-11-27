package com.englishlearning.backend.repository;

import com.englishlearning.backend.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizRepository
        extends JpaRepository<Quiz, Long> {

    List<Quiz> findByLesson_IdAndStatusTrueOrderByIdAsc(
            Long lessonId
    );
}