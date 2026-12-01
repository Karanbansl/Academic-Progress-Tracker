package com.courseprogress.tracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WeeklyGoalSummary(
        LocalDate weekStart,
        LocalDate weekEnd,
        Integer targetMinutes,
        long actualMinutes,
        BigDecimal completionPercent,
        BigDecimal cappedPercent,
        boolean goalSet
) {}
