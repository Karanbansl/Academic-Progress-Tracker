package com.courseprogress.tracker.service;

import com.courseprogress.tracker.config.CacheConfig;
import com.courseprogress.tracker.config.DashboardCacheRefresher;
import com.courseprogress.tracker.dto.CourseForm;
import com.courseprogress.tracker.dto.DashboardSummary;
import com.courseprogress.tracker.dto.ManualSessionForm;
import com.courseprogress.tracker.dto.ModuleForm;
import com.courseprogress.tracker.dto.OverallProgress;
import com.courseprogress.tracker.dto.TaskForm;
import com.courseprogress.tracker.dto.TopicForm;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.CourseModule;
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
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CacheInvalidationTest {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private ProgressService progressService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private ModuleService moduleService;

    @Autowired
    private TopicService topicService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private StudySessionService sessionService;

    @Autowired
    private GoalService goalService;

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private DashboardCacheRefresher dashboardCacheRefresher;

    @Autowired
    private WeeklyGoalRepository weeklyGoalRepository;

    @Autowired
    private StudySessionRepository sessionRepository;

    @Autowired
    private AcademicTaskRepository taskRepository;

    @Autowired
    private CourseRepository courseRepository;

    @BeforeEach
    void setUp() {
        cacheManager.getCacheNames().forEach(name -> cacheManager.getCache(name).clear());
        weeklyGoalRepository.deleteAll();
        sessionRepository.deleteAll();
        taskRepository.deleteAll();
        courseRepository.deleteAll();
    }

    @Test
    void mutationsEvictCachesAndPreventStaleDashboardReads() {
        // Populate caches
        DashboardSummary initial = dashboardService.getDashboardSummary();
        OverallProgress initialOverall = progressService.calculateOverallProgress();
        assertThat(initial.activeCourses()).isEmpty();
        assertThat(initialOverall.activeCourseCount()).isZero();

        Cache dashCache = cacheManager.getCache(CacheConfig.DASHBOARD_CACHE);
        Cache overallCache = cacheManager.getCache(CacheConfig.OVERALL_PROGRESS_CACHE);
        assertThat(dashCache).isNotNull();
        assertThat(overallCache).isNotNull();
        assertThat(dashCache.get(org.springframework.cache.interceptor.SimpleKey.EMPTY)).isNotNull();

        // 1. Course creation evicts caches
        CourseForm cf = new CourseForm();
        cf.setName("Security Engineering");
        Course course = courseService.createCourse(cf);
        assertThat(dashboardService.getDashboardSummary().activeCourses()).hasSize(1);
        assertThat(progressService.calculateOverallProgress().activeCourseCount()).isEqualTo(1);

        // 2. Topic completion evicts caches
        ModuleForm mf = new ModuleForm();
        mf.setTitle("Threat Modeling");
        CourseModule mod = moduleService.createModule(course.getId(), mf);
        TopicForm tf = new TopicForm();
        tf.setTitle("STRIDE");
        Topic topic = topicService.createTopic(mod.getId(), tf);
        topicService.updateTopicStatus(topic.getId(), TopicStatus.COMPLETED);
        assertThat(progressService.calculateOverallProgress().percentage()).isEqualByComparingTo("100.0");

        // 3. Task creation evicts caches
        TaskForm taskForm = new TaskForm();
        taskForm.setTitle("Lab 1");
        taskForm.setCourseId(course.getId());
        taskForm.setType(TaskType.ASSIGNMENT);
        taskForm.setPriority(TaskPriority.HIGH);
        taskForm.setStatus(TaskStatus.PENDING);
        taskForm.setDueAt(LocalDateTime.now(ZoneOffset.UTC).plusDays(1));
        taskService.createTask(taskForm);
        assertThat(dashboardService.getDashboardSummary().upcomingTasks()).hasSize(1);

        // 4. Study session logging & weekly goal evict caches
        ManualSessionForm sf = new ManualSessionForm();
        sf.setCourseId(course.getId());
        sf.setStartedAt(LocalDateTime.now(ZoneOffset.UTC).minusHours(1));
        sf.setDurationMinutes(45);
        sessionService.logManualSession(sf);
        goalService.setWeeklyGoal(LocalDate.now(ZoneOffset.UTC), 90);

        DashboardSummary updated = dashboardService.getDashboardSummary();
        assertThat(updated.totalStudyMinutes()).isEqualTo(45);
        assertThat(updated.weeklyGoal().goalSet()).isTrue();
        assertThat(updated.weeklyGoal().targetMinutes()).isEqualTo(90);
    }

    @Test
    void scheduledRefreshEvictsDashboardCacheForTimeDependentData() {
        dashboardService.getDashboardSummary();
        Cache dashCache = cacheManager.getCache(CacheConfig.DASHBOARD_CACHE);
        assertThat(dashCache).isNotNull();
        assertThat(dashCache.get(org.springframework.cache.interceptor.SimpleKey.EMPTY)).isNotNull();

        dashboardCacheRefresher.evictDashboardCache();

        assertThat(dashCache.get(org.springframework.cache.interceptor.SimpleKey.EMPTY)).isNull();
    }
}
