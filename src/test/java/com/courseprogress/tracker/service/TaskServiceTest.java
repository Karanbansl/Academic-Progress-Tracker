package com.courseprogress.tracker.service;

import com.courseprogress.tracker.dto.CourseForm;
import com.courseprogress.tracker.dto.TaskForm;
import com.courseprogress.tracker.dto.TaskView;
import com.courseprogress.tracker.entity.AcademicTask;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.TaskPriority;
import com.courseprogress.tracker.entity.TaskStatus;
import com.courseprogress.tracker.entity.TaskType;
import com.courseprogress.tracker.exception.DomainValidationException;
import com.courseprogress.tracker.repository.AcademicTaskRepository;
import com.courseprogress.tracker.repository.CourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TaskServiceTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private AcademicTaskRepository taskRepository;

    @Autowired
    private CourseRepository courseRepository;

    private Course course;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
        courseRepository.deleteAll();
        CourseForm cf = new CourseForm();
        cf.setName("Software Engineering");
        course = courseService.createCourse(cf);
    }

    @Test
    void overdueLogic_completedTaskIsNeverOverdue() {
        Instant now = LocalDateTime.of(2026, 11, 29, 12, 0).toInstant(ZoneOffset.UTC);

        TaskForm pastPending = buildForm("Past Assignment", LocalDateTime.of(2026, 11, 28, 12, 0), TaskStatus.PENDING);
        TaskForm pastCompleted = buildForm("Old Quiz", LocalDateTime.of(2026, 11, 27, 12, 0), TaskStatus.COMPLETED);
        TaskForm futurePending = buildForm("Upcoming Exam", LocalDateTime.of(2026, 12, 5, 12, 0), TaskStatus.PENDING);

        taskService.createTask(pastPending);
        taskService.createTask(pastCompleted);
        taskService.createTask(futurePending);

        List<TaskView> all = taskService.listTasks(null, null, null, false, now);
        assertThat(all).extracting(v -> v.task().getTitle())
                .containsExactly("Old Quiz", "Past Assignment", "Upcoming Exam");

        List<TaskView> overdue = taskService.listTasks(null, null, null, true, now);
        assertThat(overdue).extracting(v -> v.task().getTitle())
                .containsExactly("Past Assignment");
    }

    @Test
    void marksValidation_rejectsPartialOrOutOfRangeMarks() {
        TaskForm onlyObtained = buildForm("T1", LocalDateTime.of(2026, 12, 1, 10, 0), TaskStatus.PENDING);
        onlyObtained.setMarksObtained(new BigDecimal("10"));
        assertThatThrownBy(() -> taskService.createTask(onlyObtained))
                .isInstanceOf(DomainValidationException.class);

        TaskForm obtainedExceedsMax = buildForm("T2", LocalDateTime.of(2026, 12, 1, 10, 0), TaskStatus.PENDING);
        obtainedExceedsMax.setMarksObtained(new BigDecimal("25"));
        obtainedExceedsMax.setMaximumMarks(new BigDecimal("20"));
        assertThatThrownBy(() -> taskService.createTask(obtainedExceedsMax))
                .isInstanceOf(DomainValidationException.class);

        TaskForm validMarks = buildForm("T3", LocalDateTime.of(2026, 12, 1, 10, 0), TaskStatus.COMPLETED);
        validMarks.setMarksObtained(new BigDecimal("18.50"));
        validMarks.setMaximumMarks(new BigDecimal("20.00"));
        AcademicTask saved = taskService.createTask(validMarks);
        assertThat(saved.getMarksObtained()).isEqualByComparingTo("18.50");
        assertThat(saved.getMaximumMarks()).isEqualByComparingTo("20.00");
    }

    @Test
    void completeAndDeleteTask() {
        AcademicTask task = taskService.createTask(
                buildForm("Lab 1", LocalDateTime.of(2026, 12, 1, 10, 0), TaskStatus.PENDING)
        );

        AcademicTask completed = taskService.completeTask(task.getId());
        assertThat(completed.getStatus()).isEqualTo(TaskStatus.COMPLETED);

        taskService.deleteTask(task.getId());
        assertThat(taskRepository.findById(task.getId())).isEmpty();
    }

    private TaskForm buildForm(String title, LocalDateTime dueAt, TaskStatus status) {
        TaskForm form = new TaskForm();
        form.setCourseId(course.getId());
        form.setTitle(title);
        form.setType(TaskType.ASSIGNMENT);
        form.setPriority(TaskPriority.MEDIUM);
        form.setStatus(status);
        form.setDueAt(dueAt);
        return form;
    }
}
