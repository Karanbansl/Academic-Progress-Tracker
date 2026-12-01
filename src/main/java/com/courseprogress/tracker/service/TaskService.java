package com.courseprogress.tracker.service;

import com.courseprogress.tracker.config.EvictAnalyticsCaches;

import com.courseprogress.tracker.dto.TaskForm;
import com.courseprogress.tracker.dto.TaskView;
import com.courseprogress.tracker.entity.AcademicTask;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.TaskStatus;
import com.courseprogress.tracker.entity.TaskType;
import com.courseprogress.tracker.exception.DomainValidationException;
import com.courseprogress.tracker.exception.ResourceNotFoundException;
import com.courseprogress.tracker.repository.AcademicTaskRepository;
import com.courseprogress.tracker.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class TaskService {

    private final AcademicTaskRepository taskRepository;
    private final CourseRepository courseRepository;
    private final ZoneId appZoneId;

    public TaskService(
            AcademicTaskRepository taskRepository,
            CourseRepository courseRepository,
            @Value("${app.timezone:UTC}") String timezone
    ) {
        this.taskRepository = taskRepository;
        this.courseRepository = courseRepository;
        this.appZoneId = ZoneId.of(timezone);
    }

    @Transactional(readOnly = true)
    public List<TaskView> listTasks(
            Long courseId,
            TaskStatus status,
            TaskType type,
            boolean overdueOnly,
            Instant now
    ) {
        return taskRepository.findAllWithCourseOrderByDueAtAsc().stream()
                .filter(t -> courseId == null || t.getCourse().getId().equals(courseId))
                .filter(t -> status == null || t.getStatus() == status)
                .filter(t -> type == null || t.getType() == type)
                .map(t -> toTaskView(t, now))
                .filter(v -> !overdueOnly || v.overdue())
                .toList();
    }

    @Transactional(readOnly = true)
    public AcademicTask getTask(Long id) {
        return taskRepository.findByIdWithCourse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));
    }

    public TaskForm toForm(AcademicTask task) {
        TaskForm form = new TaskForm();
        form.setCourseId(task.getCourse().getId());
        form.setTitle(task.getTitle());
        form.setDescription(task.getDescription() != null ? task.getDescription() : "");
        form.setType(task.getType());
        form.setDueAt(LocalDateTime.ofInstant(task.getDueAt(), appZoneId));
        form.setPriority(task.getPriority());
        form.setStatus(task.getStatus());
        form.setMarksObtained(task.getMarksObtained());
        form.setMaximumMarks(task.getMaximumMarks());
        return form;
    }

    @EvictAnalyticsCaches
    @Transactional
    public AcademicTask createTask(TaskForm form) {
        validateMarks(form.getMarksObtained(), form.getMaximumMarks());
        Course course = courseRepository.findById(form.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + form.getCourseId()));

        AcademicTask task = new AcademicTask(
                course,
                form.getTitle().trim(),
                normalizeOptionalText(form.getDescription()),
                form.getType(),
                toInstant(form.getDueAt()),
                form.getPriority(),
                form.getStatus(),
                form.getMarksObtained(),
                form.getMaximumMarks()
        );
        return taskRepository.save(task);
    }

    @EvictAnalyticsCaches
    @Transactional
    public AcademicTask updateTask(Long id, TaskForm form) {
        validateMarks(form.getMarksObtained(), form.getMaximumMarks());
        AcademicTask task = getTask(id);
        Course course = courseRepository.findById(form.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + form.getCourseId()));

        task.setCourse(course);
        task.setTitle(form.getTitle().trim());
        task.setDescription(normalizeOptionalText(form.getDescription()));
        task.setType(form.getType());
        task.setDueAt(toInstant(form.getDueAt()));
        task.setPriority(form.getPriority());
        task.setStatus(form.getStatus());
        task.setMarksObtained(form.getMarksObtained());
        task.setMaximumMarks(form.getMaximumMarks());
        return taskRepository.save(task);
    }

    @EvictAnalyticsCaches
    @Transactional
    public AcademicTask completeTask(Long id) {
        AcademicTask task = getTask(id);
        task.setStatus(TaskStatus.COMPLETED);
        return taskRepository.save(task);
    }

    @EvictAnalyticsCaches
    @Transactional
    public void deleteTask(Long id) {
        AcademicTask task = getTask(id);
        taskRepository.delete(task);
    }

    public boolean isOverdue(AcademicTask task, Instant now) {
        return task.getStatus() != TaskStatus.COMPLETED && task.getDueAt().isBefore(now);
    }

    private TaskView toTaskView(AcademicTask task, Instant now) {
        return new TaskView(
                task,
                LocalDateTime.ofInstant(task.getDueAt(), appZoneId),
                isOverdue(task, now)
        );
    }

    private Instant toInstant(LocalDateTime localDateTime) {
        return localDateTime.atZone(appZoneId).toInstant();
    }

    private void validateMarks(BigDecimal obtained, BigDecimal maximum) {
        if (obtained == null && maximum == null) {
            return;
        }
        if (obtained == null || maximum == null) {
            throw new DomainValidationException(
                    obtained == null ? "marksObtained" : "maximumMarks",
                    "Both obtained marks and maximum marks must be supplied together."
            );
        }
        if (maximum.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainValidationException("maximumMarks", "Maximum marks must be greater than 0.");
        }
        if (obtained.compareTo(BigDecimal.ZERO) < 0 || obtained.compareTo(maximum) > 0) {
            throw new DomainValidationException(
                    "marksObtained",
                    "Obtained marks must be between 0 and maximum marks."
            );
        }
    }

    private String normalizeOptionalText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
