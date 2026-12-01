package com.courseprogress.tracker.service;

import com.courseprogress.tracker.dto.CourseForm;
import com.courseprogress.tracker.dto.StreakSummary;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.StudySession;
import com.courseprogress.tracker.entity.StudySource;
import com.courseprogress.tracker.repository.CourseRepository;
import com.courseprogress.tracker.repository.StudySessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class StreakServiceTest {

    @Autowired
    private StreakService streakService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private StudySessionRepository sessionRepository;

    @Autowired
    private CourseRepository courseRepository;

    private Course course;

    @BeforeEach
    void setUp() {
        sessionRepository.deleteAll();
        courseRepository.deleteAll();

        CourseForm cf = new CourseForm();
        cf.setName("Physics");
        course = courseService.createCourse(cf);
    }

    @Test
    void streakCountsConsecutiveQualifyingDaysOnceEachAndResetsOnMissedDay() {
        LocalDate today = LocalDate.of(2026, 11, 29);

        // Older 3-day streak (Nov 22, 23, 24)
        saveSession(LocalDate.of(2026, 11, 22), 10, 600);
        saveSession(LocalDate.of(2026, 11, 23), 10, 600);
        saveSession(LocalDate.of(2026, 11, 24), 10, 600);

        // Nov 25 missed (only 30s < 60s threshold)
        saveSession(LocalDate.of(2026, 11, 25), 10, 30);

        // Current 2-day streak (Nov 28 + Nov 29 with two sessions on Nov 29 counted once)
        saveSession(LocalDate.of(2026, 11, 28), 9, 120);
        saveSession(LocalDate.of(2026, 11, 29), 8, 900);
        saveSession(LocalDate.of(2026, 11, 29), 18, 900);

        StreakSummary summary = streakService.getStreakSummary(today, 28);
        assertThat(summary.currentStreak()).isEqualTo(2);
        assertThat(summary.longestStreak()).isEqualTo(3);
        assertThat(summary.studiedToday()).isTrue();
        assertThat(summary.calendarDays()).hasSize(28);
        assertThat(summary.calendarDays().get(27).totalMinutes()).isEqualTo(30);
    }

    @Test
    void streakResetsToZeroWhenYesterdayAndTodayBothMissed() {
        LocalDate today = LocalDate.of(2026, 11, 29);
        saveSession(LocalDate.of(2026, 11, 27), 10, 600);

        StreakSummary summary = streakService.getStreakSummary(today, 7);
        assertThat(summary.currentStreak()).isZero();
        assertThat(summary.longestStreak()).isEqualTo(1);
        assertThat(summary.studiedToday()).isFalse();
    }

    @Test
    void streakRemainsAliveMidDayWhenYesterdayWasQualified() {
        LocalDate today = LocalDate.of(2026, 11, 29);
        saveSession(LocalDate.of(2026, 11, 27), 10, 600);
        saveSession(LocalDate.of(2026, 11, 28), 10, 600);

        StreakSummary summary = streakService.getStreakSummary(today, 7);
        assertThat(summary.currentStreak()).isEqualTo(2);
        assertThat(summary.studiedToday()).isFalse();
    }

    private void saveSession(LocalDate date, int hour, long seconds) {
        sessionRepository.save(new StudySession(
                course,
                null,
                date.atTime(hour, 0).toInstant(ZoneOffset.UTC),
                seconds,
                StudySource.MANUAL,
                null
        ));
    }
}
