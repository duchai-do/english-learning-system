package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.*;
import com.englishlearning.backend.service.StudyReminderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/me/reminders")
public class StudyReminderController {

    private final StudyReminderService reminderService;

    public StudyReminderController(
            StudyReminderService reminderService
    ) {
        this.reminderService = reminderService;
    }

    // Lay danh sach nhac nho
    @GetMapping
    public List<StudyReminderResponse> getReminders(
            @AuthenticationPrincipal Jwt jwt
    ) {

        return reminderService.getReminders(
                jwt.getSubject()
        );
    }

    // Tao nhac nho
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudyReminderResponse createReminder(

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            StudyReminderRequest request

    ) {

        return reminderService.createReminder(
                jwt.getSubject(),
                request
        );
    }

    // Cap nhat nhac nho
    @PutMapping("/{reminderId}")
    public StudyReminderResponse updateReminder(

            @PathVariable("reminderId") Long reminderId,

            @AuthenticationPrincipal Jwt jwt,

            @Valid @RequestBody
            StudyReminderRequest request

    ) {

        return reminderService.updateReminder(
                reminderId,
                jwt.getSubject(),
                request
        );
    }

    // Xoa nhac nho
    @DeleteMapping("/{reminderId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReminder(

            @PathVariable("reminderId") Long reminderId,

            @AuthenticationPrincipal Jwt jwt

    ) {

        reminderService.deleteReminder(
                reminderId,
                jwt.getSubject()
        );
    }
}