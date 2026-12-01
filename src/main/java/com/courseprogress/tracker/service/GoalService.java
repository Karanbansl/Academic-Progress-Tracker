package com.courseprogress.tracker.service;

import com.courseprogress.tracker.config.CacheConfig;
import com.courseprogress.tracker.dto.WeeklyGoalSummary;
import com.courseprogress.tracker.entity.WeeklyGoal;
import com.courseprogress.tracker.exception.DomainValidationException;
import com.courseprogress.tracker.repository.StudySessionRepository;
import com.courseprogress.tracker.repository.WeeklyGoalRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.Optional;

@Service
public class GoalService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final WeeklyGoalRepository weeklyGoalRepository;
    private final StudySessionRepository sessionRepository;
    private final ZoneId zoneId;

    public GoalService(
            WeeklyGoalRepository weeklyGoalRepository,
            StudySessionRepository sessionRepository,
            @Value("${app.timezone:UTC}") String timezone
    ) {
        this.weeklyGoalRepository = weeklyGoalRepository;
        this.sessionRepository = sessionRepository;
        this.zoneId = ZoneId.of(timezone);
    }

    @CacheEvict(cacheNames = {CacheConfig.DASHBOARD_CACHE, CacheConfig.OVERALL_PROGRESS_CACHE}, allEntries = true)
    @Transactional
    public WeeklyGoal setWeeklyGoal(LocalDate referenceDate, int targetMinutes) {
        if (targetMinutes <= 0) {
            throw new DomainValidationException("targetMinutes", "Weekly target must be greater than 0");
        }
        LocalDate weekStart = weekStartFor(referenceDate);
        WeeklyGoal goal = weeklyGoalRepository.findByWeekStart(weekStart)
                .orElseGet(() -> new WeeklyGoal(weekStart, targetMinutes));
        goal.setTargetMinutes(targetMinutes);
        return weeklyGoalRepository.save(goal);
    }

    @Transactional(readOnly = true)
    public WeeklyGoalSummary getWeeklySummary(LocalDate referenceDate) {
        LocalDate weekStart = weekStartFor(referenceDate);
        LocalDate weekEnd = weekStart.plusDays(6);

        Instant startInstant = weekStart.atStartOfDay(zoneId).toInstant();
        Instant endInstant = weekStart.plusWeeks(1).atStartOfDay(zoneId).toInstant();

        long actualSeconds = sessionRepository.sumDurationSecondsBetween(startInstant, endInstant);
        long actualMinutes = actualSeconds / 60;

        Optional<WeeklyGoal> goalOpt = weeklyGoalRepository.findByWeekStart(weekStart);
        if (goalOpt.isEmpty()) {
            return new WeeklyGoalSummary(weekStart, weekEnd, null, actualMinutes, BigDecimal.ZERO, BigDecimal.ZERO, false);
        }

        int targetMinutes = goalOpt.get().getTargetMinutes();
        BigDecimal completion = BigDecimal.valueOf(actualMinutes)
                .multiply(HUNDRED)
                .divide(BigDecimal.valueOf(targetMinutes), 1, RoundingMode.HALF_UP);
        BigDecimal capped = completion.min(HUNDRED);

        return new WeeklyGoalSummary(weekStart, weekEnd, targetMinutes, actualMinutes, completion, capped, true);
    }

    public LocalDate currentLocalDate() {
        return LocalDate.now(zoneId);
    }

    public static LocalDate weekStartFor(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }
}
