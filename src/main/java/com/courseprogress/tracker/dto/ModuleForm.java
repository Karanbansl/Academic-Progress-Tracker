package com.courseprogress.tracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ModuleForm {

    @NotBlank(message = "Module title is required")
    @Size(max = 150, message = "Module title must be at most 150 characters")
    private String title = "";

    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description = "";

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
