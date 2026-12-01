package com.courseprogress.tracker.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "timer_state")
public class TimerState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "singleton_lock", nullable = false, unique = true)
    private boolean singletonLock = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TimerStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id")
    private Topic topic;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "accumulated_seconds", nullable = false)
    private long accumulatedSeconds;

    @Column(name = "last_resumed_at")
    private Instant lastResumedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected TimerState() {
    }

    public TimerState(
            TimerStatus status,
            Course course,
            Topic topic,
            Instant startedAt,
            long accumulatedSeconds,
            Instant lastResumedAt
    ) {
        this.status = status;
        this.course = course;
        this.topic = topic;
        this.startedAt = startedAt;
        this.accumulatedSeconds = accumulatedSeconds;
        this.lastResumedAt = lastResumedAt;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public TimerStatus getStatus() {
        return status;
    }

    public void setStatus(TimerStatus status) {
        this.status = status;
    }

    public Course getCourse() {
        return course;
    }

    public Topic getTopic() {
        return topic;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public long getAccumulatedSeconds() {
        return accumulatedSeconds;
    }

    public void setAccumulatedSeconds(long accumulatedSeconds) {
        this.accumulatedSeconds = accumulatedSeconds;
    }

    public Instant getLastResumedAt() {
        return lastResumedAt;
    }

    public void setLastResumedAt(Instant lastResumedAt) {
        this.lastResumedAt = lastResumedAt;
    }
}
