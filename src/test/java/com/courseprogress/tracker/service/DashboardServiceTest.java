package com.courseprogress.tracker.service;

import com.courseprogress.tracker.dto.CourseForm;
import com.courseprogress.tracker.dto.CourseProgress;
import com.courseprogress.tracker.dto.DashboardSummary;
import com.courseprogress.tracker.dto.ModuleForm;
import com.courseprogress.tracker.dto.TaskForm;
import com.courseprogress.tracker.dto.TopicForm;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.CourseModule;
import com.courseprogress.tracker.entity.ProgressMode;
import com.courseprogress.tracker.entity.StudySession;
import com.courseprogress.tracker.entity.StudySource;
import com.courseprogress.tracker.entity.TaskPriority;
import com.courseprogress.tracker.entity.TaskStatus;
import com.courseprogress.tracker.entity.TaskType;
import com.courseprogress.tracker.entity.Topic;
import com.courseprogress.tracker.entity.TopicStatus;
import com.courseprogress.tracker.repository.AcademicTaskRepository;
import com.courseprogress.tracker.repository.CourseRepository;
import com.courseprogress.tracker.repository.StudySessionRepository;
import com.courseprogress.tracker.repository.WeeklyGoalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DashboardServiceTest {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private ModuleService moduleService;

    @Autowired
    private TopicService topicService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private GoalService goalService;

    @Autowired
    private StudySessionRepository sessionRepository;

    @Autowired
    private AcademicTaskRepository taskRepository;

    @Autowired
    private WeeklyGoalRepository weeklyGoalRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void setUp() {
        cacheManager.getCacheNames().forEach(name -> cacheManager.getCache(name).clear());
        weeklyGoalRepository.deleteAll();
        sessionRepository.deleteAll();
        taskRepository.deleteAll();
        courseRepository.deleteAll();
    }

    @Test
    void getDashboardSummary_withEmptyData_returnsCleanDefaults() {
        DashboardSummary summary = dashboardService.getDashboardSummary();

        assertThat(summary.activeCourses()).isEmpty();
        assertThat(summary.upcomingTasks()).isEmpty();
        assertThat(summary.overdueTasks()).isEmpty();
        assertThat(summary.recentSessions()).isEmpty();
        assertThat(summary.weeklyGoal().goalSet()).isFalse();
        assertThat(summary.streak().currentStreak()).isZero();
        assertThat(summary.last7DaysChart()).hasSize(7);
        assertThat(summary.totalStudyMinutes()).isZero();
    }

    @Test
    void getDashboardSummary_withSampleData_populatesAnalyticsAndTasks() {
        CourseForm cf = new CourseForm();
        cf.setName("Distributed Systems");
        Course course = courseService.createCourse(cf);

        ModuleForm mf = new ModuleForm();
        mf.setTitle("Consensus");
        CourseModule mod = moduleService.createModule(course.getId(), mf);

        TopicForm tf1 = new TopicForm();
        tf1.setTitle("Raft");
        Topic t1 = topicService.createTopic(mod.getId(), tf1);
        topicService.updateTopicStatus(t1.getId(), TopicStatus.COMPLETED);

        TopicForm tf2 = new TopicForm();
        tf2.setTitle("Paxos");
        topicService.createTopic(mod.getId(), tf2);

        TaskForm upcoming = new TaskForm();
        upcoming.setTitle("Raft Lab");
        upcoming.setCourseId(course.getId());
        upcoming.setType(TaskType.ASSIGNMENT);
        upcoming.setPriority(TaskPriority.HIGH);
        upcoming.setStatus(TaskStatus.PENDING);
        upcoming.setDueAt(LocalDateTime.now(ZoneOffset.UTC).plusDays(2));
        taskService.createTask(upcoming);

        TaskForm overdue = new TaskForm();
        overdue.setTitle("Quiz 1");
        overdue.setCourseId(course.getId());
        overdue.setType(TaskType.QUIZ);
        overdue.setPriority(TaskPriority.MEDIUM);
        overdue.setStatus(TaskStatus.PENDING);
        overdue.setDueAt(LocalDateTime.now(ZoneOffset.UTC).minusDays(1));
        taskService.createTask(overdue);

        goalService.setWeeklyGoal(LocalDate.now(ZoneOffset.UTC), 120);
        sessionRepository.save(new StudySession(course, t1, Instant.now().minus(1, ChronoUnit.HOURS), 3600, StudySource.MANUAL, null));

        DashboardSummary summary = dashboardService.getDashboardSummary();
        assertThat(summary.activeCourses()).hasSize(1);
        assertThat(summary.activeCourses().get(0).studyMinutes()).isEqualTo(60);
        assertThat(summary.activeCourses().get(0).projectedFinishDate()).isNull(); // < 7 days history
        assertThat(summary.upcomingTasks()).hasSize(1);
        assertThat(summary.overdueTasks()).hasSize(1);
        assertThat(summary.weeklyGoal().goalSet()).isTrue();
        assertThat(summary.weeklyGoal().actualMinutes()).isEqualTo(60);
        assertThat(summary.recentSessions()).hasSize(1);
        assertThat(summary.totalStudyMinutes()).isEqualTo(60);
    }

    @Test
    void estimateFinishDate_requiresAtLeast7DaysHistory() {
        Course course = new Course("Test", null, ProgressMode.EQUAL);
        Course saved = courseRepository.save(course);
        CourseProgress halfDone = new CourseProgress(
                saved.getId(), ProgressMode.EQUAL, true, new BigDecimal("50.0"), 2, 1, 0, java.util.List.of());

        Instant at10Days = saved.getCreatedAt().plus(10, ChronoUnit.DAYS);
        LocalDate projected = dashboardService.estimateFinishDate(saved, halfDone, at10Days, LocalDate.of(2026, 12, 10));

        assertThat(projected).isEqualTo(LocalDate.of(2026, 12, 20));
    }
}
