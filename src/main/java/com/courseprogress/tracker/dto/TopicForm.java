package com.courseprogress.tracker.dto;

import com.courseprogress.tracker.entity.TopicStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class TopicForm {

    @NotBlank(message = "Topic title is required")
    @Size(max = 150, message = "Topic title must be at most 150 characters")
    private String title = "";

    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description = "";

    private TopicStatus status = TopicStatus.NOT_STARTED;

    @DecimalMin(value = "0.01", message = "Weight must be greater than 0")
    private BigDecimal weight;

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

    public TopicStatus getStatus() {
        return status;
    }

    public void setStatus(TopicStatus status) {
        this.status = status;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }
}
