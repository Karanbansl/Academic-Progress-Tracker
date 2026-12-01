package com.courseprogress.tracker.service;

import com.courseprogress.tracker.config.EvictAnalyticsCaches;
import com.courseprogress.tracker.dto.CourseDetailView;
import com.courseprogress.tracker.dto.CourseForm;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.CourseModule;
import com.courseprogress.tracker.entity.ProgressMode;
import com.courseprogress.tracker.entity.Topic;
import com.courseprogress.tracker.exception.ResourceNotFoundException;
import com.courseprogress.tracker.repository.CourseModuleRepository;
import com.courseprogress.tracker.repository.CourseRepository;
import com.courseprogress.tracker.repository.TopicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseModuleRepository moduleRepository;
    private final TopicRepository topicRepository;

    public CourseService(
            CourseRepository courseRepository,
            CourseModuleRepository moduleRepository,
            TopicRepository topicRepository
    ) {
        this.courseRepository = courseRepository;
        this.moduleRepository = moduleRepository;
        this.topicRepository = topicRepository;
    }

    @Transactional(readOnly = true)
    public List<Course> listAllCourses() {
        return courseRepository.findAllByOrderByArchivedAscCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Course getCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + id));
    }

    @Transactional(readOnly = true)
    public CourseDetailView getCourseDetail(Long id) {
        Course course = getCourse(id);
        List<CourseModule> modules = moduleRepository.findByCourseIdOrderByOrderIndexAscIdAsc(id);
        List<Topic> topics = topicRepository.findAllByCourseIdOrdered(id);

        Map<Long, List<Topic>> topicsByModuleId = new LinkedHashMap<>();
        for (CourseModule module : modules) {
            topicsByModuleId.put(module.getId(), new ArrayList<>());
        }
        for (Topic topic : topics) {
            topicsByModuleId
                    .computeIfAbsent(topic.getModule().getId(), ignored -> new ArrayList<>())
                    .add(topic);
        }
        return new CourseDetailView(course, modules, topicsByModuleId);
    }

    @EvictAnalyticsCaches
    @Transactional
    public Course createCourse(CourseForm form) {
        ProgressMode mode = form.getProgressMode() != null ? form.getProgressMode() : ProgressMode.EQUAL;
        Course course = new Course(
                form.getName().trim(),
                normalizeOptionalText(form.getDescription()),
                mode
        );
        return courseRepository.save(course);
    }

    @EvictAnalyticsCaches
    @Transactional
    public Course updateCourse(Long id, CourseForm form) {
        Course course = getCourse(id);
        course.setName(form.getName().trim());
        course.setDescription(normalizeOptionalText(form.getDescription()));
        if (form.getProgressMode() != null) {
            course.setProgressMode(form.getProgressMode());
        }
        return courseRepository.save(course);
    }

    @EvictAnalyticsCaches
    @Transactional
    public Course toggleArchive(Long id) {
        Course course = getCourse(id);
        course.setArchived(!course.isArchived());
        return courseRepository.save(course);
    }

    @EvictAnalyticsCaches
    @Transactional
    public void deleteCourse(Long id) {
        Course course = getCourse(id);
        courseRepository.delete(course);
    }

    private String normalizeOptionalText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
