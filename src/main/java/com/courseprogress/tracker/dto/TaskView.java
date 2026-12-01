package com.courseprogress.tracker.dto;

import com.courseprogress.tracker.entity.AcademicTask;

import java.time.LocalDateTime;

public record TaskView(
        AcademicTask task,
        LocalDateTime localDueAt,
        boolean overdue
) {
}
