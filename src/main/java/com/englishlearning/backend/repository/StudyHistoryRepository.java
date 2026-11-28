package com.englishlearning.backend.repository;

import com.englishlearning.backend.entity.StudyHistory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StudyHistoryRepository
        extends JpaRepository<StudyHistory, Long> {

    List<StudyHistory>
    findByUser_IdOrderByStartedAtDescIdDesc(
            Long userId
    );

    long countByUser_Id(Long userId);

    @Query("""
        SELECT COALESCE(SUM(s.durationSeconds), 0)
        FROM StudyHistory s
        WHERE s.user.id = :userId
        """)
    Long sumTotalDuration(
            @Param("userId") Long userId
    );

    @Query("""
        SELECT COALESCE(SUM(s.durationSeconds), 0)
        FROM StudyHistory s
        WHERE s.user.id = :userId
        AND s.endedAt >= :start
        AND s.endedAt < :end
        """)
    Long sumDailyDuration(
            @Param("userId") Long userId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}