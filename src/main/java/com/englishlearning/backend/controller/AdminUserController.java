package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.AdminUserResponse;
import com.englishlearning.backend.dto.AdminUserStatusRequest;
import com.englishlearning.backend.service.AdminUserService;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(
            AdminUserService adminUserService
    ) {
        this.adminUserService = adminUserService;
    }

    // Lay danh sach tai khoan
    @GetMapping
    public List<AdminUserResponse> getAllUsers(

            @AuthenticationPrincipal Jwt jwt

    ) {

        return adminUserService.getAllUsers(
                jwt.getSubject()
        );
    }

    // Lay thong tin chi tiet tai khoan
    @GetMapping("/{userId}")
    public AdminUserResponse getUserById(

            @PathVariable("userId") Long userId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return adminUserService.getUserById(
                userId,
                jwt.getSubject()
        );
    }

    // Khoa hoac mo khoa tai khoan
    @PatchMapping("/{userId}/status")
    public AdminUserResponse updateUserStatus(

            @PathVariable("userId") Long userId,

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            AdminUserStatusRequest request

    ) {

        return adminUserService.updateUserStatus(
                userId,
                jwt.getSubject(),
                request
        );
    }
}