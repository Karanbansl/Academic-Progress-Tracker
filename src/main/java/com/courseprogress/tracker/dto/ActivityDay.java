package com.courseprogress.tracker.dto;

import java.time.LocalDate;

public record ActivityDay(
        LocalDate date,
        long totalMinutes,
        boolean qualified,
        int level
) {}
