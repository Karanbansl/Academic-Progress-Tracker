package com.courseprogress.tracker.dto;

import com.courseprogress.tracker.entity.ProgressMode;

import java.math.BigDecimal;
import java.util.List;

public record CourseProgress(
        Long courseId,
        ProgressMode mode,
        boolean available,
        BigDecimal percentage,
        int totalTopics,
        int completedTopics,
        int missingWeightCount,
        List<String> missingWeightTopics
) {
}
