package com.courseprogress.tracker.controller;

import com.courseprogress.tracker.dto.WeeklyGoalForm;
import com.courseprogress.tracker.dto.WeeklyGoalSummary;
import com.courseprogress.tracker.exception.DomainValidationException;
import com.courseprogress.tracker.service.GoalService;
import com.courseprogress.tracker.service.StreakService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/goals")
public class GoalController {

    private static final int CALENDAR_DAYS = 28;

    private final GoalService goalService;
    private final StreakService streakService;

    public GoalController(GoalService goalService, StreakService streakService) {
        this.goalService = goalService;
        this.streakService = streakService;
    }

    @GetMapping
    public String goalsPage(Model model) {
        WeeklyGoalSummary summary = populateGoalsModel(model);
        if (!model.containsAttribute("weeklyGoalForm")) {
            WeeklyGoalForm form = new WeeklyGoalForm();
            if (summary.goalSet() && summary.targetMinutes() != null) {
                form.setTargetMinutes(summary.targetMinutes());
            }
            model.addAttribute("weeklyGoalForm", form);
        }
        return "goals/index";
    }

    @PostMapping("/weekly")
    public String saveWeeklyGoal(
            @Valid @ModelAttribute("weeklyGoalForm") WeeklyGoalForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (!bindingResult.hasErrors()) {
            try {
                goalService.setWeeklyGoal(goalService.currentLocalDate(), form.getTargetMinutes());
                redirectAttributes.addFlashAttribute("successMessage", "Weekly study goal saved.");
                return "redirect:/goals";
            } catch (DomainValidationException ex) {
                bindingResult.rejectValue(ex.getField(), "invalid.goal", ex.getMessage());
            }
        }
        populateGoalsModel(model);
        return "goals/index";
    }

    private WeeklyGoalSummary populateGoalsModel(Model model) {
        LocalDate today = goalService.currentLocalDate();
        WeeklyGoalSummary summary = goalService.getWeeklySummary(today);
        model.addAttribute("activePage", "goals");
        model.addAttribute("weeklySummary", summary);
        model.addAttribute("streakSummary", streakService.getStreakSummary(today, CALENDAR_DAYS));
        return summary;
    }
}
