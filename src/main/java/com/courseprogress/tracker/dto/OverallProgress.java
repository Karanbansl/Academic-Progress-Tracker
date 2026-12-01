package com.courseprogress.tracker.dto;

import java.math.BigDecimal;

public record OverallProgress(
        BigDecimal percentage,
        int activeCourseCount,
        int includedCourseCount,
        int unavailableCourseCount
) {
}
