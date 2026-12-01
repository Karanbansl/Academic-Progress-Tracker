package com.courseprogress.tracker.controller;

import com.courseprogress.tracker.dto.ModuleForm;
import com.courseprogress.tracker.entity.CourseModule;
import com.courseprogress.tracker.service.ModuleService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ModuleController {

    private final ModuleService moduleService;

    public ModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @PostMapping("/courses/{courseId}/modules")
    public String createModule(
            @PathVariable Long courseId,
            @Valid @ModelAttribute("moduleForm") ModuleForm moduleForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Module title is required (max 150 characters).");
            return "redirect:/courses/" + courseId;
        }
        moduleService.createModule(courseId, moduleForm);
        redirectAttributes.addFlashAttribute("successMessage", "Module added.");
        return "redirect:/courses/" + courseId;
    }

    @PostMapping("/modules/{moduleId}/edit")
    public String updateModule(
            @PathVariable Long moduleId,
            @Valid @ModelAttribute ModuleForm moduleForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        CourseModule existing = moduleService.getModule(moduleId);
        Long courseId = existing.getCourse().getId();
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Module title is required (max 150 characters).");
            return "redirect:/courses/" + courseId;
        }
        moduleService.updateModule(moduleId, moduleForm);
        redirectAttributes.addFlashAttribute("successMessage", "Module updated.");
        return "redirect:/courses/" + courseId;
    }

    @PostMapping("/modules/{moduleId}/move")
    public String moveModule(
            @PathVariable Long moduleId,
            @RequestParam int direction
    ) {
        Long courseId = moduleService.moveModule(moduleId, direction);
        return "redirect:/courses/" + courseId;
    }

    @PostMapping("/modules/{moduleId}/delete")
    public String deleteModule(
            @PathVariable Long moduleId,
            RedirectAttributes redirectAttributes
    ) {
        Long courseId = moduleService.deleteModule(moduleId);
        redirectAttributes.addFlashAttribute("successMessage", "Module deleted.");
        return "redirect:/courses/" + courseId;
    }
}
