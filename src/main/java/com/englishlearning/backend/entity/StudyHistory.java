package com.englishlearning.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "study_history")
public class StudyHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lesson_id")
    private Lesson lesson;

    @Column(name = "activity_type",
            nullable = false, length = 30)
    private String activityType;

    @Column(name = "duration_seconds", nullable = false)
    private Integer durationSeconds;

    @Column(nullable = false, length = 20)
    private String platform;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "ended_at", nullable = false)
    private LocalDateTime endedAt;

    protected StudyHistory() {
    }

    public StudyHistory(
            User user,
            Lesson lesson,
            String activityType,
            Integer durationSeconds,
            String platform,
            LocalDateTime startedAt,
            LocalDateTime endedAt
    ) {
        this.user = user;
        this.lesson = lesson;
        this.activityType = activityType;
        this.durationSeconds = durationSeconds;
        this.platform = platform;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Lesson getLesson() {
        return lesson;
    }

    public String getActivityType() {
        return activityType;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public String getPlatform() {
        return platform;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getEndedAt() {
        return endedAt;
    }
}