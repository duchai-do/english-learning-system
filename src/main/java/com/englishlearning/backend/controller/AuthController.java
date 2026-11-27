package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.RegisterRequest;
import com.englishlearning.backend.dto.RegisterResponse;
import com.englishlearning.backend.dto.LoginRequest;
import com.englishlearning.backend.dto.LoginResponse;

import com.englishlearning.backend.service.AuthService;
import com.englishlearning.backend.service.LoginService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final LoginService loginService;

    public AuthController(
            AuthService authService,
            LoginService loginService
    ) {
        this.authService = authService;
        this.loginService = loginService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(
            @Valid @RequestBody RegisterRequest request
    ) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        return loginService.login(request);
    }
}