package com.courseprogress.tracker.dto;

import com.courseprogress.tracker.entity.Course;

import java.time.LocalDate;

public record CourseAnalyticsItem(
        Course course,
        CourseProgress progress,
        long studyMinutes,
        LocalDate projectedFinishDate
) {}
