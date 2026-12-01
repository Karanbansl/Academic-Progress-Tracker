package com.courseprogress.tracker.service;

import com.courseprogress.tracker.config.CacheConfig;
import com.courseprogress.tracker.dto.CourseProgress;
import com.courseprogress.tracker.dto.OverallProgress;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.ProgressMode;
import com.courseprogress.tracker.entity.Topic;
import com.courseprogress.tracker.entity.TopicStatus;
import com.courseprogress.tracker.repository.CourseRepository;
import com.courseprogress.tracker.repository.TopicRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProgressService {

    private static final BigDecimal ZERO_PERCENT = BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final int DIVISION_SCALE = 6;
    private static final int DISPLAY_SCALE = 1;

    private final CourseRepository courseRepository;
    private final TopicRepository topicRepository;

    public ProgressService(CourseRepository courseRepository, TopicRepository topicRepository) {
        this.courseRepository = courseRepository;
        this.topicRepository = topicRepository;
    }

    @Transactional(readOnly = true)
    public CourseProgress calculateCourseProgress(Course course, List<Topic> topics) {
        int totalTopics = topics.size();
        int completedTopics = (int) topics.stream()
                .filter(t -> t.getStatus() == TopicStatus.COMPLETED)
                .count();

        ProgressMode mode = course.getProgressMode() != null ? course.getProgressMode() : ProgressMode.EQUAL;
        if (totalTopics == 0) {
            return new CourseProgress(course.getId(), mode, true, ZERO_PERCENT, 0, 0, 0, List.of());
        }

        if (mode == ProgressMode.EQUAL) {
            BigDecimal percentage = BigDecimal.valueOf(completedTopics)
                    .multiply(HUNDRED)
                    .divide(BigDecimal.valueOf(totalTopics), DIVISION_SCALE, RoundingMode.HALF_UP)
                    .setScale(DISPLAY_SCALE, RoundingMode.HALF_UP);
            return new CourseProgress(
                    course.getId(), mode, true, percentage, totalTopics, completedTopics, 0, List.of()
            );
        }

        List<String> missingWeightTopics = new ArrayList<>();
        BigDecimal totalWeight = BigDecimal.ZERO;
        BigDecimal completedWeight = BigDecimal.ZERO;

        for (Topic topic : topics) {
            BigDecimal weight = topic.getWeight();
            if (weight == null || weight.compareTo(BigDecimal.ZERO) <= 0) {
                missingWeightTopics.add(topic.getTitle());
                continue;
            }
            totalWeight = totalWeight.add(weight);
            if (topic.getStatus() == TopicStatus.COMPLETED) {
                completedWeight = completedWeight.add(weight);
            }
        }

        if (!missingWeightTopics.isEmpty()) {
            return new CourseProgress(
                    course.getId(),
                    mode,
                    false,
                    null,
                    totalTopics,
                    completedTopics,
                    missingWeightTopics.size(),
                    List.copyOf(missingWeightTopics)
            );
        }

        if (totalWeight.compareTo(BigDecimal.ZERO) == 0) {
            return new CourseProgress(course.getId(), mode, true, ZERO_PERCENT, totalTopics, completedTopics, 0, List.of());
        }

        BigDecimal percentage = completedWeight
                .multiply(HUNDRED)
                .divide(totalWeight, DIVISION_SCALE, RoundingMode.HALF_UP)
                .setScale(DISPLAY_SCALE, RoundingMode.HALF_UP);

        return new CourseProgress(
                course.getId(), mode, true, percentage, totalTopics, completedTopics, 0, List.of()
        );
    }

    @Transactional(readOnly = true)
    public Map<Long, CourseProgress> calculateProgressForCourses(List<Course> courses) {
        Map<Long, CourseProgress> result = new LinkedHashMap<>();
        if (courses.isEmpty()) {
            return result;
        }

        List<Long> courseIds = courses.stream().map(Course::getId).toList();
        Map<Long, List<Topic>> topicsByCourseId = new LinkedHashMap<>();
        for (Long id : courseIds) {
            topicsByCourseId.put(id, new ArrayList<>());
        }
        for (Topic topic : topicRepository.findAllByCourseIdIn(courseIds)) {
            topicsByCourseId
                    .computeIfAbsent(topic.getModule().getCourse().getId(), ignored -> new ArrayList<>())
                    .add(topic);
        }

        for (Course course : courses) {
            List<Topic> topics = topicsByCourseId.getOrDefault(course.getId(), List.of());
            result.put(course.getId(), calculateCourseProgress(course, topics));
        }
        return result;
    }

    @Cacheable(CacheConfig.OVERALL_PROGRESS_CACHE)
    @Transactional(readOnly = true)
    public OverallProgress calculateOverallProgress() {
        List<Course> activeCourses = courseRepository.findAllByOrderByArchivedAscCreatedAtDesc()
                .stream()
                .filter(c -> !c.isArchived())
                .toList();

        if (activeCourses.isEmpty()) {
            return new OverallProgress(ZERO_PERCENT, 0, 0, 0);
        }

        Map<Long, CourseProgress> progressMap = calculateProgressForCourses(activeCourses);
        BigDecimal sum = BigDecimal.ZERO;
        int included = 0;
        int unavailable = 0;

        for (Course course : activeCourses) {
            CourseProgress cp = progressMap.get(course.getId());
            if (cp != null && cp.available() && cp.percentage() != null) {
                sum = sum.add(cp.percentage());
                included++;
            } else {
                unavailable++;
            }
        }

        BigDecimal average = included == 0
                ? ZERO_PERCENT
                : sum.divide(BigDecimal.valueOf(included), DIVISION_SCALE, RoundingMode.HALF_UP)
                        .setScale(DISPLAY_SCALE, RoundingMode.HALF_UP);

        return new OverallProgress(average, activeCourses.size(), included, unavailable);
    }
}
