package com.courseprogress.tracker.service;

import com.courseprogress.tracker.dto.CourseForm;
import com.courseprogress.tracker.dto.WeeklyGoalSummary;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.StudySession;
import com.courseprogress.tracker.entity.StudySource;
import com.courseprogress.tracker.exception.DomainValidationException;
import com.courseprogress.tracker.repository.CourseRepository;
import com.courseprogress.tracker.repository.StudySessionRepository;
import com.courseprogress.tracker.repository.WeeklyGoalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class GoalServiceTest {

    @Autowired
    private GoalService goalService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private WeeklyGoalRepository weeklyGoalRepository;

    @Autowired
    private StudySessionRepository sessionRepository;

    @Autowired
    private CourseRepository courseRepository;

    private Course course;

    @BeforeEach
    void setUp() {
        weeklyGoalRepository.deleteAll();
        sessionRepository.deleteAll();
        courseRepository.deleteAll();

        CourseForm cf = new CourseForm();
        cf.setName("Calculus");
        course = courseService.createCourse(cf);
    }

    @Test
    void weeklySummary_respectsMondayToSundayWeekBoundaries() {
        // Reference week: Mon 2026-11-23 to Sun 2026-11-29
        LocalDate wednesday = LocalDate.of(2026, 11, 25);
        goalService.setWeeklyGoal(wednesday, 120);

        // Before week (Sun 2026-11-22 23:59 UTC) -> excluded
        saveSession(LocalDate.of(2026, 11, 22).atTime(23, 59).toInstant(ZoneOffset.UTC), 3600);
        // Inside week (Mon 2026-11-23 00:00 UTC + Sun 2026-11-29 23:00 UTC) -> included (60m + 30m = 90m)
        saveSession(LocalDate.of(2026, 11, 23).atTime(0, 0).toInstant(ZoneOffset.UTC), 3600);
        saveSession(LocalDate.of(2026, 11, 29).atTime(23, 0).toInstant(ZoneOffset.UTC), 1800);
        // Next week (Mon 2026-11-30 00:00 UTC) -> excluded
        saveSession(LocalDate.of(2026, 11, 30).atTime(0, 0).toInstant(ZoneOffset.UTC), 3600);

        WeeklyGoalSummary summary = goalService.getWeeklySummary(wednesday);
        assertThat(summary.goalSet()).isTrue();
        assertThat(summary.weekStart()).isEqualTo(LocalDate.of(2026, 11, 23));
        assertThat(summary.weekEnd()).isEqualTo(LocalDate.of(2026, 11, 29));
        assertThat(summary.actualMinutes()).isEqualTo(90);
        assertThat(summary.completionPercent()).isEqualByComparingTo(new BigDecimal("75.0"));
        assertThat(summary.cappedPercent()).isEqualByComparingTo(new BigDecimal("75.0"));
    }

    @Test
    void weeklySummary_capsDisplayPercentAt100WhileRetainingActual() {
        LocalDate day = LocalDate.of(2026, 11, 25);
        goalService.setWeeklyGoal(day, 60);
        saveSession(day.atTime(10, 0).toInstant(ZoneOffset.UTC), 5400); // 90m

        WeeklyGoalSummary summary = goalService.getWeeklySummary(day);
        assertThat(summary.actualMinutes()).isEqualTo(90);
        assertThat(summary.completionPercent()).isEqualByComparingTo(new BigDecimal("150.0"));
        assertThat(summary.cappedPercent()).isEqualByComparingTo(new BigDecimal("100.0"));
    }

    @Test
    void setWeeklyGoal_nonPositiveTarget_throwsDomainValidationException() {
        assertThatThrownBy(() -> goalService.setWeeklyGoal(LocalDate.of(2026, 11, 25), 0))
                .isInstanceOf(DomainValidationException.class);
    }

    private void saveSession(Instant startedAt, long seconds) {
        sessionRepository.save(new StudySession(course, null, startedAt, seconds, StudySource.MANUAL, null));
    }
}
