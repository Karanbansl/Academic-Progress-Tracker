package com.courseprogress.tracker.controller;

import com.courseprogress.tracker.dto.CourseDetailView;
import com.courseprogress.tracker.dto.CourseForm;
import com.courseprogress.tracker.dto.CourseProgress;
import com.courseprogress.tracker.dto.ModuleForm;
import com.courseprogress.tracker.dto.TopicForm;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.ProgressMode;
import com.courseprogress.tracker.entity.Topic;
import com.courseprogress.tracker.entity.TopicStatus;
import com.courseprogress.tracker.service.CourseService;
import com.courseprogress.tracker.service.ProgressService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;
    private final ProgressService progressService;

    public CourseController(CourseService courseService, ProgressService progressService) {
        this.courseService = courseService;
        this.progressService = progressService;
    }

    @GetMapping
    public String listCourses(Model model) {
        List<Course> courses = courseService.listAllCourses();
        model.addAttribute("courses", courses);
        model.addAttribute("progressByCourseId", progressService.calculateProgressForCourses(courses));
        model.addAttribute("overallProgress", progressService.calculateOverallProgress());
        if (!model.containsAttribute("courseForm")) {
            model.addAttribute("courseForm", new CourseForm());
        }
        model.addAttribute("progressModes", ProgressMode.values());
        return "courses/list";
    }

    @PostMapping
    public String createCourse(
            @Valid @ModelAttribute("courseForm") CourseForm courseForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            List<Course> courses = courseService.listAllCourses();
            model.addAttribute("courses", courses);
            model.addAttribute("progressByCourseId", progressService.calculateProgressForCourses(courses));
            model.addAttribute("overallProgress", progressService.calculateOverallProgress());
            model.addAttribute("progressModes", ProgressMode.values());
            return "courses/list";
        }
        Course created = courseService.createCourse(courseForm);
        redirectAttributes.addFlashAttribute("successMessage", "Course created.");
        return "redirect:/courses/" + created.getId();
    }

    @GetMapping("/{id}")
    public String showCourse(@PathVariable Long id, Model model) {
        CourseDetailView detail = courseService.getCourseDetail(id);
        List<Topic> allTopics = detail.topicsByModuleId().values().stream()
                .flatMap(List::stream)
                .toList();
        CourseProgress progress = progressService.calculateCourseProgress(detail.course(), allTopics);

        model.addAttribute("course", detail.course());
        model.addAttribute("modules", detail.modules());
        model.addAttribute("topicsByModuleId", detail.topicsByModuleId());
        model.addAttribute("progress", progress);
        if (!model.containsAttribute("moduleForm")) {
            model.addAttribute("moduleForm", new ModuleForm());
        }
        if (!model.containsAttribute("topicForm")) {
            model.addAttribute("topicForm", new TopicForm());
        }
        model.addAttribute("topicStatuses", TopicStatus.values());
        return "courses/detail";
    }

    @GetMapping("/{id}/edit")
    public String showEditCourse(@PathVariable Long id, Model model) {
        Course course = courseService.getCourse(id);
        CourseForm form = new CourseForm();
        form.setName(course.getName());
        form.setDescription(course.getDescription() != null ? course.getDescription() : "");
        form.setProgressMode(course.getProgressMode());

        model.addAttribute("course", course);
        model.addAttribute("courseForm", form);
        model.addAttribute("progressModes", ProgressMode.values());
        return "courses/edit";
    }

    @PostMapping("/{id}/edit")
    public String updateCourse(
            @PathVariable Long id,
            @Valid @ModelAttribute("courseForm") CourseForm courseForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("course", courseService.getCourse(id));
            model.addAttribute("progressModes", ProgressMode.values());
            return "courses/edit";
        }
        courseService.updateCourse(id, courseForm);
        redirectAttributes.addFlashAttribute("successMessage", "Course updated.");
        return "redirect:/courses/" + id;
    }

    @PostMapping("/{id}/archive")
    public String toggleArchive(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Course updated = courseService.toggleArchive(id);
        redirectAttributes.addFlashAttribute("successMessage",
                updated.isArchived() ? "Course archived." : "Course unarchived.");
        return "redirect:/courses/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteCourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        courseService.deleteCourse(id);
        redirectAttributes.addFlashAttribute("successMessage", "Course deleted.");
        return "redirect:/courses";
    }
}
