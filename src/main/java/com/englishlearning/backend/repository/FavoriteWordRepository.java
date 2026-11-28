package com.englishlearning.backend.repository;

import com.englishlearning.backend.entity.FavoriteWord;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteWordRepository
        extends JpaRepository<FavoriteWord, Long> {

    List<FavoriteWord>
    findByUser_IdOrderByCreatedAtDescIdDesc(
            Long userId
    );

    Optional<FavoriteWord>
    findByUser_IdAndVocabulary_Id(
            Long userId,
            Long vocabularyId
    );

    boolean existsByUser_IdAndVocabulary_Id(
            Long userId,
            Long vocabularyId
    );
}