package com.courseprogress.tracker.dto;

import com.courseprogress.tracker.entity.StudySession;

import java.time.LocalDateTime;

public record StudySessionView(
        StudySession session,
        LocalDateTime localStartedAt,
        String formattedDuration
) {}
