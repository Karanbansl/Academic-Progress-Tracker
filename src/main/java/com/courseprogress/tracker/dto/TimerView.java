package com.courseprogress.tracker.dto;

import com.courseprogress.tracker.entity.TimerState;

public record TimerView(
        TimerState timerState,
        long elapsedSeconds,
        String formattedElapsed
) {}
