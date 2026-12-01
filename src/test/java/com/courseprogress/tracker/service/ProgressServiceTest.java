package com.courseprogress.tracker.service;

import com.courseprogress.tracker.dto.CourseForm;
import com.courseprogress.tracker.dto.CourseProgress;
import com.courseprogress.tracker.dto.ModuleForm;
import com.courseprogress.tracker.dto.OverallProgress;
import com.courseprogress.tracker.dto.TopicForm;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.CourseModule;
import com.courseprogress.tracker.entity.ProgressMode;
import com.courseprogress.tracker.entity.Topic;
import com.courseprogress.tracker.entity.TopicStatus;
import com.courseprogress.tracker.repository.CourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProgressServiceTest {

    @Autowired
    private ProgressService progressService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private ModuleService moduleService;

    @Autowired
    private TopicService topicService;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void clearCaches() {
        cacheManager.getCacheNames().forEach(name -> cacheManager.getCache(name).clear());
    }

    @BeforeEach
    void clean() {
        courseRepository.deleteAll();
    }

    @Test
    void equalMode_zeroTopics_returnsZeroPercent() {
        Course course = new Course("Empty", null, ProgressMode.EQUAL);
        CourseProgress progress = progressService.calculateCourseProgress(course, List.of());

        assertThat(progress.available()).isTrue();
        assertThat(progress.percentage()).isEqualByComparingTo("0.0");
    }

    @Test
    void equalMode_ignoresInProgressAndRoundsToOneDecimal() {
        Course course = new Course("DSA", null, ProgressMode.EQUAL);
        CourseModule mod = new CourseModule(course, "M1", null, 1);

        Topic t1 = new Topic(mod, "T1", null, null, 1);
        t1.setStatus(TopicStatus.COMPLETED);
        Topic t2 = new Topic(mod, "T2", null, null, 2);
        t2.setStatus(TopicStatus.IN_PROGRESS);
        Topic t3 = new Topic(mod, "T3", null, null, 3);
        t3.setStatus(TopicStatus.NOT_STARTED);

        CourseProgress progress = progressService.calculateCourseProgress(course, List.of(t1, t2, t3));

        assertThat(progress.available()).isTrue();
        assertThat(progress.completedTopics()).isEqualTo(1);
        assertThat(progress.totalTopics()).isEqualTo(3);
        assertThat(progress.percentage()).isEqualByComparingTo("33.3");
    }

    @Test
    void weightedMode_missingWeight_marksUnavailable() {
        Course course = new Course("Systems", null, ProgressMode.WEIGHTED);
        CourseModule mod = new CourseModule(course, "M1", null, 1);

        Topic t1 = new Topic(mod, "T1", null, new BigDecimal("2.00"), 1);
        t1.setStatus(TopicStatus.COMPLETED);
        Topic t2 = new Topic(mod, "Unweighted Topic", null, null, 2);

        CourseProgress progress = progressService.calculateCourseProgress(course, List.of(t1, t2));

        assertThat(progress.available()).isFalse();
        assertThat(progress.percentage()).isNull();
        assertThat(progress.missingWeightCount()).isEqualTo(1);
        assertThat(progress.missingWeightTopics()).containsExactly("Unweighted Topic");
    }

    @Test
    void weightedMode_validWeights_calculatesExactWeightedPercentage() {
        Course course = new Course("Math", null, ProgressMode.WEIGHTED);
        CourseModule mod = new CourseModule(course, "M1", null, 1);

        Topic t1 = new Topic(mod, "T1", null, new BigDecimal("1.00"), 1);
        t1.setStatus(TopicStatus.COMPLETED);
        Topic t2 = new Topic(mod, "T2", null, new BigDecimal("3.00"), 2);
        t2.setStatus(TopicStatus.NOT_STARTED);

        CourseProgress progress = progressService.calculateCourseProgress(course, List.of(t1, t2));

        assertThat(progress.available()).isTrue();
        assertThat(progress.percentage()).isEqualByComparingTo("25.0");
    }

    @Test
    void overallProgress_usesArithmeticMeanOfActiveCoursesOnly() {
        // Active course 1: 1/1 = 100.0%
        Course c1 = createCourse("C1", ProgressMode.EQUAL, false);
        CourseModule m1 = createModule(c1.getId(), "M1");
        createTopic(m1.getId(), "T1", TopicStatus.COMPLETED, null);

        // Active course 2: 0/2 = 0.0%
        Course c2 = createCourse("C2", ProgressMode.EQUAL, false);
        CourseModule m2 = createModule(c2.getId(), "M2");
        createTopic(m2.getId(), "T2a", TopicStatus.NOT_STARTED, null);
        createTopic(m2.getId(), "T2b", TopicStatus.NOT_STARTED, null);

        // Archived course 3: 100.0%, must be excluded from overall progress
        Course c3 = createCourse("C3", ProgressMode.EQUAL, true);
        CourseModule m3 = createModule(c3.getId(), "M3");
        createTopic(m3.getId(), "T3", TopicStatus.COMPLETED, null);

        OverallProgress overall = progressService.calculateOverallProgress();

        // Arithmetic mean of 100.0 and 0.0 = 50.0 (not weighted by topic count 1/3 = 33.3)
        assertThat(overall.activeCourseCount()).isEqualTo(2);
        assertThat(overall.includedCourseCount()).isEqualTo(2);
        assertThat(overall.unavailableCourseCount()).isEqualTo(0);
        assertThat(overall.percentage()).isEqualByComparingTo("50.0");
    }

    private Course createCourse(String name, ProgressMode mode, boolean archived) {
        CourseForm form = new CourseForm();
        form.setName(name);
        form.setProgressMode(mode);
        Course created = courseService.createCourse(form);
        if (archived) {
            return courseService.toggleArchive(created.getId());
        }
        return created;
    }

    private CourseModule createModule(Long courseId, String title) {
        ModuleForm form = new ModuleForm();
        form.setTitle(title);
        return moduleService.createModule(courseId, form);
    }

    private Topic createTopic(Long moduleId, String title, TopicStatus status, BigDecimal weight) {
        TopicForm form = new TopicForm();
        form.setTitle(title);
        form.setStatus(status);
        form.setWeight(weight);
        return topicService.createTopic(moduleId, form);
    }
}
