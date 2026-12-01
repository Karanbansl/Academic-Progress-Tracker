package com.courseprogress.tracker.dto;

import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.CourseModule;
import com.courseprogress.tracker.entity.Topic;

import java.util.List;
import java.util.Map;

public record CourseDetailView(
        Course course,
        List<CourseModule> modules,
        Map<Long, List<Topic>> topicsByModuleId
) {
}
