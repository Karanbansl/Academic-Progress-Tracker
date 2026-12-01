package com.courseprogress.tracker.controller;

import com.courseprogress.tracker.dto.TopicForm;
import com.courseprogress.tracker.entity.Topic;
import com.courseprogress.tracker.entity.TopicStatus;
import com.courseprogress.tracker.service.ModuleService;
import com.courseprogress.tracker.service.TopicService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TopicController {

    private final TopicService topicService;
    private final ModuleService moduleService;

    public TopicController(TopicService topicService, ModuleService moduleService) {
        this.topicService = topicService;
        this.moduleService = moduleService;
    }

    @PostMapping("/modules/{moduleId}/topics")
    public String createTopic(
            @PathVariable Long moduleId,
            @Valid @ModelAttribute("topicForm") TopicForm topicForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        Long courseId = moduleService.getModule(moduleId).getCourse().getId();
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Topic title is required and weight (if set) must be greater than 0.");
            return "redirect:/courses/" + courseId;
        }
        topicService.createTopic(moduleId, topicForm);
        redirectAttributes.addFlashAttribute("successMessage", "Topic added.");
        return "redirect:/courses/" + courseId;
    }

    @PostMapping("/topics/{topicId}/edit")
    public String updateTopic(
            @PathVariable Long topicId,
            @Valid @ModelAttribute TopicForm topicForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        Topic existing = topicService.getTopic(topicId);
        Long courseId = existing.getModule().getCourse().getId();
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Topic title is required and weight (if set) must be greater than 0.");
            return "redirect:/courses/" + courseId;
        }
        topicService.updateTopic(topicId, topicForm);
        redirectAttributes.addFlashAttribute("successMessage", "Topic updated.");
        return "redirect:/courses/" + courseId;
    }

    @PostMapping("/topics/{topicId}/status")
    public String updateTopicStatus(
            @PathVariable Long topicId,
            @RequestParam TopicStatus status
    ) {
        Long courseId = topicService.updateTopicStatus(topicId, status);
        return "redirect:/courses/" + courseId;
    }

    @PostMapping("/topics/{topicId}/move")
    public String moveTopic(
            @PathVariable Long topicId,
            @RequestParam int direction
    ) {
        Long courseId = topicService.moveTopic(topicId, direction);
        return "redirect:/courses/" + courseId;
    }

    @PostMapping("/topics/{topicId}/delete")
    public String deleteTopic(
            @PathVariable Long topicId,
            RedirectAttributes redirectAttributes
    ) {
        Long courseId = topicService.deleteTopic(topicId);
        redirectAttributes.addFlashAttribute("successMessage", "Topic deleted.");
        return "redirect:/courses/" + courseId;
    }
}
