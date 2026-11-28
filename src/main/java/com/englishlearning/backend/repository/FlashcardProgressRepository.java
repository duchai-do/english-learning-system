package com.englishlearning.backend.repository;

import com.englishlearning.backend.entity.FlashcardProgress;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FlashcardProgressRepository
        extends JpaRepository<FlashcardProgress, Long> {

    Optional<FlashcardProgress>
    findByUser_IdAndVocabulary_Id(
            Long userId,
            Long vocabularyId
    );

    List<FlashcardProgress>
    findByUser_IdAndVocabulary_Lesson_Id(
            Long userId,
            Long lessonId
    );
}