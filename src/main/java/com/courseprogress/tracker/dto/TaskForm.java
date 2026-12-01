package com.courseprogress.tracker.dto;

import com.courseprogress.tracker.entity.TaskPriority;
import com.courseprogress.tracker.entity.TaskStatus;
import com.courseprogress.tracker.entity.TaskType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TaskForm {

    @NotNull(message = "Course is required")
    private Long courseId;

    @NotBlank(message = "Task title is required")
    @Size(max = 150, message = "Task title must be at most 150 characters")
    private String title = "";

    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description = "";

    @NotNull(message = "Task type is required")
    private TaskType type = TaskType.ASSIGNMENT;

    @NotNull(message = "Due date/time is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dueAt;

    @NotNull(message = "Priority is required")
    private TaskPriority priority = TaskPriority.MEDIUM;

    @NotNull(message = "Status is required")
    private TaskStatus status = TaskStatus.PENDING;

    @DecimalMin(value = "0.00", message = "Obtained marks cannot be negative")
    private BigDecimal marksObtained;

    @DecimalMin(value = "0.01", message = "Maximum marks must be greater than 0")
    private BigDecimal maximumMarks;

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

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

    public TaskType getType() {
        return type;
    }

    public void setType(TaskType type) {
        this.type = type;
    }

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public void setDueAt(LocalDateTime dueAt) {
        this.dueAt = dueAt;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public BigDecimal getMarksObtained() {
        return marksObtained;
    }

    public void setMarksObtained(BigDecimal marksObtained) {
        this.marksObtained = marksObtained;
    }

    public BigDecimal getMaximumMarks() {
        return maximumMarks;
    }

    public void setMaximumMarks(BigDecimal maximumMarks) {
        this.maximumMarks = maximumMarks;
    }
}
