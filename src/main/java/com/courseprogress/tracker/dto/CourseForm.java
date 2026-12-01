package com.courseprogress.tracker.dto;

import com.courseprogress.tracker.entity.ProgressMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CourseForm {

    @NotBlank(message = "Course name is required")
    @Size(max = 150, message = "Course name must be at most 150 characters")
    private String name = "";

    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description = "";

    @NotNull(message = "Progress mode is required")
    private ProgressMode progressMode = ProgressMode.EQUAL;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProgressMode getProgressMode() {
        return progressMode;
    }

    public void setProgressMode(ProgressMode progressMode) {
        this.progressMode = progressMode;
    }
}
