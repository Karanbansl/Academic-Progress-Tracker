package com.courseprogress.tracker.dto;

import java.util.List;

public record StreakSummary(
        int currentStreak,
        int longestStreak,
        boolean studiedToday,
        List<ActivityDay> calendarDays
) {}
