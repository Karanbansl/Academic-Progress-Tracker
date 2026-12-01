package com.courseprogress.tracker.service;

import com.courseprogress.tracker.dto.ActivityDay;
import com.courseprogress.tracker.dto.StreakSummary;
import com.courseprogress.tracker.entity.StudySession;
import com.courseprogress.tracker.repository.StudySessionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

@Service
public class StreakService {

    private final StudySessionRepository sessionRepository;
    private final ZoneId zoneId;
    private final long minQualifyingSeconds;

    public StreakService(
            StudySessionRepository sessionRepository,
            @Value("${app.timezone:UTC}") String timezone,
            @Value("${app.streak.min-seconds:60}") long minQualifyingSeconds
    ) {
        this.sessionRepository = sessionRepository;
        this.zoneId = ZoneId.of(timezone);
        this.minQualifyingSeconds = minQualifyingSeconds;
    }

    @Transactional(readOnly = true)
    public StreakSummary getStreakSummary(LocalDate today, int calendarDaysCount) {
        Map<LocalDate, Long> secondsByDay = new HashMap<>();
        for (StudySession session : sessionRepository.findAll()) {
            LocalDate day = session.getStartedAt().atZone(zoneId).toLocalDate();
            secondsByDay.merge(day, session.getDurationSeconds(), Long::sum);
        }

        Set<LocalDate> qualifiedDays = new TreeSet<>();
        for (Map.Entry<LocalDate, Long> entry : secondsByDay.entrySet()) {
            if (entry.getValue() >= minQualifyingSeconds) {
                qualifiedDays.add(entry.getKey());
            }
        }

        boolean studiedToday = qualifiedDays.contains(today);
        int currentStreak = computeCurrentStreak(today, qualifiedDays);
        int longestStreak = computeLongestStreak(qualifiedDays);

        List<ActivityDay> calendar = buildCalendar(today, calendarDaysCount, secondsByDay, qualifiedDays);
        return new StreakSummary(currentStreak, longestStreak, studiedToday, calendar);
    }

    private int computeCurrentStreak(LocalDate today, Set<LocalDate> qualifiedDays) {
        LocalDate cursor = qualifiedDays.contains(today) ? today : today.minusDays(1);
        if (!qualifiedDays.contains(cursor)) {
            return 0;
        }
        int streak = 0;
        while (qualifiedDays.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    private int computeLongestStreak(Set<LocalDate> qualifiedDays) {
        int longest = 0;
        int current = 0;
        LocalDate previous = null;
        for (LocalDate day : qualifiedDays) {
            if (previous != null && previous.plusDays(1).equals(day)) {
                current++;
            } else {
                current = 1;
            }
            if (current > longest) {
                longest = current;
            }
            previous = day;
        }
        return longest;
    }

    private List<ActivityDay> buildCalendar(
            LocalDate today,
            int daysCount,
            Map<LocalDate, Long> secondsByDay,
            Set<LocalDate> qualifiedDays
    ) {
        int count = Math.max(1, daysCount);
        List<ActivityDay> days = new ArrayList<>(count);
        LocalDate start = today.minusDays(count - 1L);
        for (int i = 0; i < count; i++) {
            LocalDate d = start.plusDays(i);
            long mins = secondsByDay.getOrDefault(d, 0L) / 60;
            boolean qualified = qualifiedDays.contains(d);
            int level = activityLevel(mins, qualified);
            days.add(new ActivityDay(d, mins, qualified, level));
        }
        return days;
    }

    private static int activityLevel(long minutes, boolean qualified) {
        if (!qualified) {
            return 0;
        }
        if (minutes >= 90) {
            return 3;
        }
        if (minutes >= 30) {
            return 2;
        }
        return 1;
    }
}
