package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.FavoriteWordResponse;
import com.englishlearning.backend.entity.*;
import com.englishlearning.backend.repository.*;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FavoriteWordService {

    private final FavoriteWordRepository favoriteWordRepository;
    private final UserRepository userRepository;
    private final VocabularyRepository vocabularyRepository;

    public FavoriteWordService(
            FavoriteWordRepository favoriteWordRepository,
            UserRepository userRepository,
            VocabularyRepository vocabularyRepository
    ) {

        this.favoriteWordRepository =
                favoriteWordRepository;

        this.userRepository =
                userRepository;

        this.vocabularyRepository =
                vocabularyRepository;
    }

    // Lay danh sach tu vung yeu thich
    @Transactional(readOnly = true)
    public List<FavoriteWordResponse> getFavorites(
            String username
    ) {

        User user = getActiveUser(username);

        return favoriteWordRepository
                .findByUser_IdOrderByCreatedAtDescIdDesc(
                        user.getId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Them tu vung yeu thich
    @Transactional
    public FavoriteWordResponse addFavorite(
            Long vocabularyId,
            String username
    ) {

        User user = getActiveUser(username);

        Vocabulary vocabulary =
                vocabularyRepository
                        .findById(vocabularyId)
                        .filter(item ->
                                Boolean.TRUE.equals(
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
                                        "Vocabulary not found"
                                )
                        );

        // Kiem tra tu vung da duoc yeu thich
        if (favoriteWordRepository
                .existsByUser_IdAndVocabulary_Id(
                        user.getId(),
                        vocabularyId
                )) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Word is already in favorites"
            );
        }

        FavoriteWord favoriteWord =
                new FavoriteWord();

        favoriteWord.setUser(user);
        favoriteWord.setVocabulary(vocabulary);

        try {

            FavoriteWord savedFavorite =
                    favoriteWordRepository.saveAndFlush(
                            favoriteWord
                    );

            return toResponse(savedFavorite);

        } catch (DataIntegrityViolationException ex) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Favorite word data conflict"
            );
        }
    }

    // Xoa tu vung khoi danh sach yeu thich
    @Transactional
    public void removeFavorite(
            Long vocabularyId,
            String username
    ) {

        User user = getActiveUser(username);

        FavoriteWord favoriteWord =
                favoriteWordRepository
                        .findByUser_IdAndVocabulary_Id(
                                user.getId(),
                                vocabularyId
                        )
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Favorite word not found"
                                )
                        );

        favoriteWordRepository.delete(favoriteWord);
    }

    // Kiem tra tai khoan dang hoat dong
    private User getActiveUser(String username) {

        return userRepository
                .findByUsername(username)
                .filter(user ->
                        Boolean.TRUE.equals(
                                user.getStatus()
                        ))
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Account unavailable"
                        )
                );
    }

    // Chuyen Entity sang DTO
    private FavoriteWordResponse toResponse(
            FavoriteWord favoriteWord
    ) {

        Vocabulary vocabulary =
                favoriteWord.getVocabulary();

        return new FavoriteWordResponse(

                favoriteWord.getId(),
                vocabulary.getId(),
                vocabulary.getLesson().getId(),

                vocabulary.getWord(),
                vocabulary.getPhonetic(),
                vocabulary.getWordType(),
                vocabulary.getMeaning(),

                vocabulary.getExampleSentence(),
                vocabulary.getExampleTranslation(),

                vocabulary.getAudioUrl(),
                vocabulary.getImageUrl(),

                favoriteWord.getCreatedAt()
        );
    }
}