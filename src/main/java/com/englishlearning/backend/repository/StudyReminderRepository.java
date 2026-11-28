package com.englishlearning.backend.repository;

import com.englishlearning.backend.entity.StudyReminder;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudyReminderRepository
        extends JpaRepository<StudyReminder, Long> {

    List<StudyReminder>
    findByUser_IdOrderByReminderTimeAscIdAsc(
            Long userId
    );

    Optional<StudyReminder>
    findByIdAndUser_Id(
            Long id,
            Long userId
    );

    boolean existsByUser_IdAndReminderTime(
            Long userId,
            LocalTime reminderTime
    );

    boolean existsByUser_IdAndReminderTimeAndIdNot(
            Long userId,
            LocalTime reminderTime,
            Long id
    );
}