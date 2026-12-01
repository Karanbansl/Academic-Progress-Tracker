package com.courseprogress.tracker.dto;

import java.time.LocalDate;

public record DailyStudyPoint(
        LocalDate date,
        String label,
        long minutes,
        int heightPercent
) {}
