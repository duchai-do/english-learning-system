package com.englishlearning.backend.repository;

import com.englishlearning.backend.entity.LearningProgress;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LearningProgressRepository
        extends JpaRepository<LearningProgress, Long> {

    Optional<LearningProgress>
    findByUser_IdAndLesson_Id(
            Long userId,
            Long lessonId
    );

    List<LearningProgress>
    findByUser_IdOrderByUpdatedAtDescIdDesc(
            Long userId
    );

    long countByUser_IdAndStatus(
            Long userId,
            String status
    );
}