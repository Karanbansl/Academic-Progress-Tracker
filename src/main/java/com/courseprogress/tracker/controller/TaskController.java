package com.courseprogress.tracker.controller;

import com.courseprogress.tracker.dto.TaskForm;
import com.courseprogress.tracker.entity.AcademicTask;
import com.courseprogress.tracker.entity.TaskPriority;
import com.courseprogress.tracker.entity.TaskStatus;
import com.courseprogress.tracker.entity.TaskType;
import com.courseprogress.tracker.exception.DomainValidationException;
import com.courseprogress.tracker.service.CourseService;
import com.courseprogress.tracker.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Instant;

@Controller
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;
    private final CourseService courseService;

    public TaskController(TaskService taskService, CourseService courseService) {
        this.taskService = taskService;
        this.courseService = courseService;
    }

    @GetMapping
    public String listTasks(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskType type,
            @RequestParam(defaultValue = "false") boolean overdueOnly,
            Model model
    ) {
        populateListModel(model, courseId, status, type, overdueOnly);
        if (!model.containsAttribute("taskForm")) {
            model.addAttribute("taskForm", new TaskForm());
        }
        return "tasks/list";
    }

    @PostMapping
    public String createTask(
            @Valid @ModelAttribute("taskForm") TaskForm taskForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (!bindingResult.hasErrors()) {
            try {
                taskService.createTask(taskForm);
                redirectAttributes.addFlashAttribute("successMessage", "Task created.");
                return "redirect:/tasks";
            } catch (DomainValidationException ex) {
                bindingResult.rejectValue(ex.getField(), "invalid.marks", ex.getMessage());
            }
        }
        populateListModel(model, null, null, null, false);
        return "tasks/list";
    }

    @GetMapping("/{id}/edit")
    public String showEditTask(@PathVariable Long id, Model model) {
        AcademicTask task = taskService.getTask(id);
        model.addAttribute("task", task);
        model.addAttribute("taskForm", taskService.toForm(task));
        populateFormOptions(model);
        return "tasks/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateTask(
            @PathVariable Long id,
            @Valid @ModelAttribute("taskForm") TaskForm taskForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (!bindingResult.hasErrors()) {
            try {
                taskService.updateTask(id, taskForm);
                redirectAttributes.addFlashAttribute("successMessage", "Task updated.");
                return "redirect:/tasks";
            } catch (DomainValidationException ex) {
                bindingResult.rejectValue(ex.getField(), "invalid.marks", ex.getMessage());
            }
        }
        model.addAttribute("task", taskService.getTask(id));
        populateFormOptions(model);
        return "tasks/edit";
    }

    @PostMapping("/{id}/complete")
    public String completeTask(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        taskService.completeTask(id);
        redirectAttributes.addFlashAttribute("successMessage", "Task marked completed.");
        return "redirect:/tasks";
    }

    @PostMapping("/{id}/delete")
    public String deleteTask(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        taskService.deleteTask(id);
        redirectAttributes.addFlashAttribute("successMessage", "Task deleted.");
        return "redirect:/tasks";
    }

    private void populateListModel(
            Model model,
            Long courseId,
            TaskStatus status,
            TaskType type,
            boolean overdueOnly
    ) {
        model.addAttribute("tasks", taskService.listTasks(courseId, status, type, overdueOnly, Instant.now()));
        model.addAttribute("selectedCourseId", courseId);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedType", type);
        model.addAttribute("overdueOnly", overdueOnly);
        populateFormOptions(model);
    }

    private void populateFormOptions(Model model) {
        model.addAttribute("courses", courseService.listAllCourses());
        model.addAttribute("taskTypes", TaskType.values());
        model.addAttribute("taskPriorities", TaskPriority.values());
        model.addAttribute("taskStatuses", TaskStatus.values());
    }
}
