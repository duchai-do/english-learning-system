package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.FavoriteWordResponse;
import com.englishlearning.backend.service.FavoriteWordService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/me/favorites")
public class FavoriteWordController {

    private final FavoriteWordService favoriteWordService;

    public FavoriteWordController(
            FavoriteWordService favoriteWordService
    ) {

        this.favoriteWordService =
                favoriteWordService;
    }

    // Lay danh sach tu yeu thich
    @GetMapping
    public List<FavoriteWordResponse> getFavorites(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return favoriteWordService.getFavorites(
                jwt.getSubject()
        );
    }

    // Them tu yeu thich
    @PostMapping("/{vocabularyId}")
    @ResponseStatus(HttpStatus.CREATED)
    public FavoriteWordResponse addFavorite(

            @PathVariable("vocabularyId")
            Long vocabularyId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return favoriteWordService.addFavorite(
                vocabularyId,
                jwt.getSubject()
        );
    }

    // Bo yeu thich
    @DeleteMapping("/{vocabularyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFavorite(

            @PathVariable("vocabularyId")
            Long vocabularyId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        favoriteWordService.removeFavorite(
                vocabularyId,
                jwt.getSubject()
        );
    }
}