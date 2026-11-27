package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.UserProfileResponse;
import com.englishlearning.backend.service.UserService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserProfileResponse getCurrentUser(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return userService.getCurrentUser(
                jwt.getSubject()
        );
    }
}