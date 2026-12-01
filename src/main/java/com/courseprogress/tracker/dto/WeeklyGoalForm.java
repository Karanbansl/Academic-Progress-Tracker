package com.courseprogress.tracker.dto;

import jakarta.validation.constraints.Min;

public class WeeklyGoalForm {

    @Min(value = 1, message = "Weekly target must be at least 1 minute")
    private int targetMinutes;

    public int getTargetMinutes() {
        return targetMinutes;
    }

    public void setTargetMinutes(int targetMinutes) {
        this.targetMinutes = targetMinutes;
    }
}
