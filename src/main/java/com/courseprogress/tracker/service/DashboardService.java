package com.courseprogress.tracker.service;

import com.courseprogress.tracker.config.CacheConfig;
import com.courseprogress.tracker.dto.ActivityDay;
import com.courseprogress.tracker.dto.CourseAnalyticsItem;
import com.courseprogress.tracker.dto.CourseProgress;
import com.courseprogress.tracker.dto.DailyStudyPoint;
import com.courseprogress.tracker.dto.DashboardSummary;
import com.courseprogress.tracker.dto.OverallProgress;
import com.courseprogress.tracker.dto.StreakSummary;
import com.courseprogress.tracker.dto.StudySessionView;
import com.courseprogress.tracker.dto.TaskView;
import com.courseprogress.tracker.dto.WeeklyGoalSummary;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.TaskStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class DashboardService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final int RECENT_SESSIONS_LIMIT = 5;
    private static final int TASK_LIST_LIMIT = 5;

    private final CourseService courseService;
    private final ProgressService progressService;
    private final TaskService taskService;
    private final StudySessionService sessionService;
    private final GoalService goalService;
    private final StreakService streakService;
    private final ZoneId zoneId;

    public DashboardService(
            CourseService courseService,
            ProgressService progressService,
            TaskService taskService,
            StudySessionService sessionService,
            GoalService goalService,
            StreakService streakService,
            @Value("${app.timezone:UTC}") String timezone
    ) {
        this.courseService = courseService;
        this.progressService = progressService;
        this.taskService = taskService;
        this.sessionService = sessionService;
        this.goalService = goalService;
        this.streakService = streakService;
        this.zoneId = ZoneId.of(timezone);
    }

    @Cacheable(CacheConfig.DASHBOARD_CACHE)
    @Transactional(readOnly = true)
    public DashboardSummary getDashboardSummary() {
        return getDashboardSummary(Instant.now());
    }

    @Transactional(readOnly = true)
    public DashboardSummary getDashboardSummary(Instant now) {
        LocalDate today = now.atZone(zoneId).toLocalDate();

        OverallProgress overallProgress = progressService.calculateOverallProgress();

        List<Course> activeCourseEntities = courseService.listAllCourses().stream()
                .filter(c -> !c.isArchived())
                .toList();
        Map<Long, CourseProgress> progressMap = progressService.calculateProgressForCourses(activeCourseEntities);

        List<StudySessionView> allSessions = sessionService.listSessions();
        Map<Long, Long> secondsByCourse = new HashMap<>();
        long totalSeconds = 0;
        for (StudySessionView sv : allSessions) {
            long dur = sv.session().getDurationSeconds();
            totalSeconds += dur;
            secondsByCourse.merge(sv.session().getCourse().getId(), dur, Long::sum);
        }

        List<CourseAnalyticsItem> activeCourses = activeCourseEntities.stream()
                .map(c -> {
                    CourseProgress cp = progressMap.get(c.getId());
                    long studyMins = secondsByCourse.getOrDefault(c.getId(), 0L) / 60;
                    LocalDate projected = estimateFinishDate(c, cp, now, today);
                    return new CourseAnalyticsItem(c, cp, studyMins, projected);
                })
                .toList();

        List<TaskView> allTasks = taskService.listTasks(null, null, null, false, now);
        List<TaskView> overdueTasks = allTasks.stream()
                .filter(TaskView::overdue)
                .limit(TASK_LIST_LIMIT)
                .toList();
        List<TaskView> upcomingTasks = allTasks.stream()
                .filter(tv -> tv.task().getStatus() != TaskStatus.COMPLETED && !tv.overdue())
                .limit(TASK_LIST_LIMIT)
                .toList();

        WeeklyGoalSummary weeklyGoal = goalService.getWeeklySummary(today);
        StreakSummary streak = streakService.getStreakSummary(today, 28);
        List<StudySessionView> recentSessions = allSessions.stream()
                .limit(RECENT_SESSIONS_LIMIT)
                .toList();

        List<DailyStudyPoint> last7DaysChart = buildLast7DaysChart(streak.calendarDays());

        return new DashboardSummary(
                overallProgress,
                activeCourses,
                upcomingTasks,
                overdueTasks,
                weeklyGoal,
                streak,
                recentSessions,
                last7DaysChart,
                totalSeconds / 60
        );
    }

    /**
     * Estimates projected finish date only when at least 7 days of history and
     * positive completion progress (&gt; 0% and &lt; 100%) exist.
     */
    LocalDate estimateFinishDate(Course course, CourseProgress progress, Instant now, LocalDate today) {
        if (progress == null || !progress.available() || progress.completedTopics() < 1) {
            return null;
        }
        BigDecimal pct = progress.percentage();
        if (pct.compareTo(BigDecimal.ZERO) <= 0 || pct.compareTo(HUNDRED) >= 0) {
            return null;
        }
        long daysElapsed = Duration.between(course.getCreatedAt(), now).toDays();
        if (daysElapsed < 7) {
            return null;
        }
        BigDecimal remainingPct = HUNDRED.subtract(pct);
        long remainingDays = remainingPct
                .multiply(BigDecimal.valueOf(daysElapsed))
                .divide(pct, 0, RoundingMode.CEILING)
                .longValue();
        return today.plusDays(Math.max(1, remainingDays));
    }

    private List<DailyStudyPoint> buildLast7DaysChart(List<ActivityDay> calendarDays) {
        int size = calendarDays.size();
        int from = Math.max(0, size - 7);
        List<ActivityDay> last7 = calendarDays.subList(from, size);
        long maxMinutes = last7.stream().mapToLong(ActivityDay::totalMinutes).max().orElse(0L);

        return last7.stream()
                .map(d -> {
                    int height = maxMinutes > 0
                            ? (int) Math.round((d.totalMinutes() * 100.0) / maxMinutes)
                            : 0;
                    String label = d.date().getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
                    return new DailyStudyPoint(d.date(), label, d.totalMinutes(), height);
                })
                .toList();
    }
}
