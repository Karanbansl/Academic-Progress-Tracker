package com.courseprogress.tracker.controller;

import com.courseprogress.tracker.dto.ManualSessionForm;
import com.courseprogress.tracker.exception.DomainValidationException;
import com.courseprogress.tracker.service.CourseService;
import com.courseprogress.tracker.service.StudySessionService;
import com.courseprogress.tracker.service.StudyTimerService;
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
@RequestMapping("/study")
public class StudyController {

    private final StudySessionService sessionService;
    private final StudyTimerService timerService;
    private final CourseService courseService;

    public StudyController(
            StudySessionService sessionService,
            StudyTimerService timerService,
            CourseService courseService
    ) {
        this.sessionService = sessionService;
        this.timerService = timerService;
        this.courseService = courseService;
    }

    @GetMapping
    public String studyPage(Model model) {
        populateStudyModel(model);
        if (!model.containsAttribute("manualSessionForm")) {
            model.addAttribute("manualSessionForm", new ManualSessionForm());
        }
        return "study/index";
    }

    @PostMapping("/manual")
    public String logManualSession(
            @Valid @ModelAttribute("manualSessionForm") ManualSessionForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (!bindingResult.hasErrors()) {
            try {
                sessionService.logManualSession(form);
                redirectAttributes.addFlashAttribute("successMessage", "Study session logged.");
                return "redirect:/study";
            } catch (DomainValidationException ex) {
                bindingResult.rejectValue(ex.getField(), "invalid.session", ex.getMessage());
            }
        }
        populateStudyModel(model);
        return "study/index";
    }

    @PostMapping("/timer/start")
    public String startTimer(
            @RequestParam Long courseId,
            @RequestParam(required = false) Long topicId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            timerService.startTimer(courseId, topicId);
            redirectAttributes.addFlashAttribute("successMessage", "Timer started.");
        } catch (IllegalStateException | DomainValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/study";
    }

    @PostMapping("/timer/pause")
    public String pauseTimer(RedirectAttributes redirectAttributes) {
        timerService.pauseTimer(Instant.now());
        redirectAttributes.addFlashAttribute("successMessage", "Timer paused.");
        return "redirect:/study";
    }

    @PostMapping("/timer/resume")
    public String resumeTimer(RedirectAttributes redirectAttributes) {
        timerService.resumeTimer(Instant.now());
        redirectAttributes.addFlashAttribute("successMessage", "Timer resumed.");
        return "redirect:/study";
    }

    @PostMapping("/timer/stop")
    public String stopTimer(RedirectAttributes redirectAttributes) {
        timerService.stopTimer(Instant.now());
        redirectAttributes.addFlashAttribute("successMessage", "Timer stopped and session saved.");
        return "redirect:/study";
    }

    @PostMapping("/session/{id}/delete")
    public String deleteSession(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        sessionService.deleteSession(id);
        redirectAttributes.addFlashAttribute("successMessage", "Study session deleted.");
        return "redirect:/study";
    }

    private void populateStudyModel(Model model) {
        long totalSeconds = sessionService.sumTotalSeconds();
        model.addAttribute("activePage", "study");
        model.addAttribute("activeTimer", timerService.getActiveTimer().orElse(null));
        model.addAttribute("sessions", sessionService.listSessions());
        model.addAttribute("totalStudyTime", StudySessionService.formatDuration(totalSeconds));
        model.addAttribute("courses", courseService.listAllCourses());
        model.addAttribute("topics", sessionService.listAllTopicsWithCourse());
    }
}
