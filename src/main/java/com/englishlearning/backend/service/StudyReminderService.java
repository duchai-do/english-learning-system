package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.*;
import com.englishlearning.backend.entity.*;
import com.englishlearning.backend.repository.*;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class StudyReminderService {

    private final StudyReminderRepository reminderRepository;
    private final UserRepository userRepository;

    public StudyReminderService(
            StudyReminderRepository reminderRepository,
            UserRepository userRepository
    ) {
        this.reminderRepository = reminderRepository;
        this.userRepository = userRepository;
    }

    // Lay danh sach nhac nho
    @Transactional(readOnly = true)
    public List<StudyReminderResponse> getReminders(
            String username
    ) {

        User user = getActiveUser(username);

        return reminderRepository
                .findByUser_IdOrderByReminderTimeAscIdAsc(
                        user.getId()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Tao nhac nho moi
    @Transactional
    public StudyReminderResponse createReminder(
            String username,
            StudyReminderRequest request
    ) {

        User user = getActiveUser(username);

        LocalTime reminderTime = request.reminderTime()
                .truncatedTo(ChronoUnit.SECONDS);

        validateTimezone(request.timezone());

        if (reminderRepository
                .existsByUser_IdAndReminderTime(
                        user.getId(),
                        reminderTime
                )) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Reminder time already exists"
            );
        }

        StudyReminder reminder = new StudyReminder();

        reminder.setUser(user);

        applyRequest(reminder, request);

        return saveReminder(reminder);
    }

    // Cap nhat nhac nho
    @Transactional
    public StudyReminderResponse updateReminder(
            Long reminderId,
            String username,
            StudyReminderRequest request
    ) {

        User user = getActiveUser(username);

        StudyReminder reminder = getOwnedReminder(
                reminderId,
                user.getId()
        );

        LocalTime reminderTime = request.reminderTime()
                .truncatedTo(ChronoUnit.SECONDS);

        validateTimezone(request.timezone());

        if (reminderRepository
                .existsByUser_IdAndReminderTimeAndIdNot(
                        user.getId(),
                        reminderTime,
                        reminderId
                )) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Reminder time already exists"
            );
        }

        applyRequest(reminder, request);

        return saveReminder(reminder);
    }

    // Xoa nhac nho
    @Transactional
    public void deleteReminder(
            Long reminderId,
            String username
    ) {

        User user = getActiveUser(username);

        StudyReminder reminder = getOwnedReminder(
                reminderId,
                user.getId()
        );

        reminderRepository.delete(reminder);
    }

    // Cap nhat du lieu tu Request
    private void applyRequest(
            StudyReminder reminder,
            StudyReminderRequest request
    ) {

        reminder.setTitle(request.title().trim());

        reminder.setReminderTime(
                request.reminderTime()
                        .truncatedTo(ChronoUnit.SECONDS)
        );

        reminder.setTimezone(request.timezone());

        reminder.setDailyGoalMinutes(
                request.dailyGoalMinutes()
        );

        reminder.setIsEnabled(
                request.isEnabled()
        );
    }

    // Kiem tra mui gio
    private void validateTimezone(String timezone) {

        if (!ZoneId.getAvailableZoneIds()
                .contains(timezone)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid timezone"
            );
        }
    }

    // Luu nhac nho vao database
    private StudyReminderResponse saveReminder(
            StudyReminder reminder
    ) {

        try {

            return toResponse(
                    reminderRepository.saveAndFlush(
                            reminder
                    )
            );

        } catch (DataIntegrityViolationException ex) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Reminder data conflict"
            );
        }
    }

    // Kiem tra tai khoan
    private User getActiveUser(String username) {

        return userRepository.findByUsername(username)
                .filter(user ->
                        Boolean.TRUE.equals(user.getStatus())
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Account unavailable"
                        )
                );
    }

    // Kiem tra quyen so huu
    private StudyReminder getOwnedReminder(
            Long reminderId,
            Long userId
    ) {

        return reminderRepository
                .findByIdAndUser_Id(
                        reminderId,
                        userId
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Reminder not found"
                        )
                );
    }

    // Chuyen Entity sang DTO
    private StudyReminderResponse toResponse(
            StudyReminder reminder
    ) {

        return new StudyReminderResponse(

                reminder.getId(),
                reminder.getTitle(),
                reminder.getReminderTime(),
                reminder.getTimezone(),
                reminder.getDailyGoalMinutes(),
                reminder.getIsEnabled(),
                reminder.getCreatedAt(),
                reminder.getUpdatedAt()
        );
    }
}