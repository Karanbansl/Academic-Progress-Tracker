package com.courseprogress.tracker.dto;

import java.util.List;

public record DashboardSummary(
        OverallProgress overallProgress,
        List<CourseAnalyticsItem> activeCourses,
        List<TaskView> upcomingTasks,
        List<TaskView> overdueTasks,
        WeeklyGoalSummary weeklyGoal,
        StreakSummary streak,
        List<StudySessionView> recentSessions,
        List<DailyStudyPoint> last7DaysChart,
        long totalStudyMinutes
) {}
