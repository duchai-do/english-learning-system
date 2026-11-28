package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.*;
import com.englishlearning.backend.service.AdminTopicService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/topics")
public class AdminTopicController {

    private final AdminTopicService adminTopicService;

    public AdminTopicController(
            AdminTopicService adminTopicService
    ) {
        this.adminTopicService = adminTopicService;
    }

    // Lay danh sach chu de
    @GetMapping
    public List<AdminTopicResponse> getAllTopics(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return adminTopicService.getAllTopics(
                jwt.getSubject()
        );
    }

    // Lay chi tiet chu de
    @GetMapping("/{topicId}")
    public AdminTopicResponse getTopic(

            @PathVariable("topicId") Long topicId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        return adminTopicService.getTopic(
                topicId,
                jwt.getSubject()
        );
    }

    // Them chu de
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminTopicResponse createTopic(

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            AdminTopicRequest request

    ) {

        return adminTopicService.createTopic(
                jwt.getSubject(),
                request
        );
    }

    // Chinh sua chu de
    @PutMapping("/{topicId}")
    public AdminTopicResponse updateTopic(

            @PathVariable("topicId") Long topicId,

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            AdminTopicRequest request

    ) {

        return adminTopicService.updateTopic(
                topicId,
                jwt.getSubject(),
                request
        );
    }

    // An hoac hien chu de
    @PatchMapping("/{topicId}/status")
    public AdminTopicResponse updateStatus(

            @PathVariable("topicId") Long topicId,

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            AdminTopicStatusRequest request

    ) {

        return adminTopicService.updateStatus(
                topicId,
                jwt.getSubject(),
                request
        );
    }
}