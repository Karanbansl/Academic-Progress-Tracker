package com.courseprogress.tracker.service;

import com.courseprogress.tracker.config.EvictAnalyticsCaches;

import com.courseprogress.tracker.dto.ModuleForm;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.CourseModule;
import com.courseprogress.tracker.exception.ResourceNotFoundException;
import com.courseprogress.tracker.repository.CourseModuleRepository;
import com.courseprogress.tracker.repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ModuleService {

    private final CourseRepository courseRepository;
    private final CourseModuleRepository moduleRepository;

    public ModuleService(CourseRepository courseRepository, CourseModuleRepository moduleRepository) {
        this.courseRepository = courseRepository;
        this.moduleRepository = moduleRepository;
    }

    @Transactional(readOnly = true)
    public CourseModule getModule(Long moduleId) {
        return moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module not found: " + moduleId));
    }

    @EvictAnalyticsCaches
    @Transactional
    public CourseModule createModule(Long courseId, ModuleForm form) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + courseId));
        int nextOrder = moduleRepository.findMaxOrderIndexByCourseId(courseId) + 1;
        CourseModule module = new CourseModule(
                course,
                form.getTitle().trim(),
                normalizeOptionalText(form.getDescription()),
                nextOrder
        );
        return moduleRepository.save(module);
    }

    @EvictAnalyticsCaches
    @Transactional
    public CourseModule updateModule(Long moduleId, ModuleForm form) {
        CourseModule module = getModule(moduleId);
        module.setTitle(form.getTitle().trim());
        module.setDescription(normalizeOptionalText(form.getDescription()));
        return moduleRepository.save(module);
    }

    @EvictAnalyticsCaches
    @Transactional
    public Long moveModule(Long moduleId, int direction) {
        CourseModule target = getModule(moduleId);
        Long courseId = target.getCourse().getId();
        List<CourseModule> siblings = moduleRepository.findByCourseIdOrderByOrderIndexAscIdAsc(courseId);

        int idx = -1;
        for (int i = 0; i < siblings.size(); i++) {
            siblings.get(i).setOrderIndex(i + 1);
            if (siblings.get(i).getId().equals(moduleId)) {
                idx = i;
            }
        }
        int swapIdx = idx + (direction < 0 ? -1 : 1);
        if (idx >= 0 && swapIdx >= 0 && swapIdx < siblings.size()) {
            CourseModule current = siblings.get(idx);
            CourseModule adjacent = siblings.get(swapIdx);
            int tempOrder = current.getOrderIndex();
            current.setOrderIndex(adjacent.getOrderIndex());
            adjacent.setOrderIndex(tempOrder);
        }
        moduleRepository.saveAll(siblings);
        return courseId;
    }

    @EvictAnalyticsCaches
    @Transactional
    public Long deleteModule(Long moduleId) {
        CourseModule module = getModule(moduleId);
        Long courseId = module.getCourse().getId();
        moduleRepository.delete(module);
        return courseId;
    }

    private String normalizeOptionalText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
