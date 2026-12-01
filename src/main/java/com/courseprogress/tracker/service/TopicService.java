package com.courseprogress.tracker.service;

import com.courseprogress.tracker.config.EvictAnalyticsCaches;

import com.courseprogress.tracker.dto.TopicForm;
import com.courseprogress.tracker.entity.CourseModule;
import com.courseprogress.tracker.entity.Topic;
import com.courseprogress.tracker.entity.TopicStatus;
import com.courseprogress.tracker.exception.ResourceNotFoundException;
import com.courseprogress.tracker.repository.CourseModuleRepository;
import com.courseprogress.tracker.repository.TopicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TopicService {

    private final CourseModuleRepository moduleRepository;
    private final TopicRepository topicRepository;

    public TopicService(CourseModuleRepository moduleRepository, TopicRepository topicRepository) {
        this.moduleRepository = moduleRepository;
        this.topicRepository = topicRepository;
    }

    @Transactional(readOnly = true)
    public Topic getTopic(Long topicId) {
        return topicRepository.findById(topicId)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found: " + topicId));
    }

    /**
     * Resolves the owning course id inside a transaction; Topic.module is lazy and
     * open-in-view is disabled, so callers must not navigate the association themselves.
     */
    @Transactional(readOnly = true)
    public Long getCourseIdForTopic(Long topicId) {
        return getTopic(topicId).getModule().getCourse().getId();
    }

    @EvictAnalyticsCaches
    @Transactional
    public Topic createTopic(Long moduleId, TopicForm form) {
        CourseModule module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module not found: " + moduleId));
        int nextOrder = topicRepository.findMaxOrderIndexByModuleId(moduleId) + 1;
        Topic topic = new Topic(
                module,
                form.getTitle().trim(),
                normalizeOptionalText(form.getDescription()),
                form.getWeight(),
                nextOrder
        );
        if (form.getStatus() != null) {
            topic.setStatus(form.getStatus());
        }
        return topicRepository.save(topic);
    }

    @EvictAnalyticsCaches
    @Transactional
    public Topic updateTopic(Long topicId, TopicForm form) {
        Topic topic = getTopic(topicId);
        topic.setTitle(form.getTitle().trim());
        topic.setDescription(normalizeOptionalText(form.getDescription()));
        topic.setWeight(form.getWeight());
        if (form.getStatus() != null) {
            topic.setStatus(form.getStatus());
        }
        return topicRepository.save(topic);
    }

    @EvictAnalyticsCaches
    @Transactional
    public Long updateTopicStatus(Long topicId, TopicStatus status) {
        Topic topic = getTopic(topicId);
        if (status == null) {
            throw new IllegalArgumentException("Topic status is required.");
        }
        topic.setStatus(status);
        topicRepository.save(topic);
        return topic.getModule().getCourse().getId();
    }

    @EvictAnalyticsCaches
    @Transactional
    public Long moveTopic(Long topicId, int direction) {
        Topic target = getTopic(topicId);
        Long moduleId = target.getModule().getId();
        Long courseId = target.getModule().getCourse().getId();
        List<Topic> siblings = topicRepository.findByModuleIdOrderByOrderIndexAscIdAsc(moduleId);

        int idx = -1;
        for (int i = 0; i < siblings.size(); i++) {
            siblings.get(i).setOrderIndex(i + 1);
            if (siblings.get(i).getId().equals(topicId)) {
                idx = i;
            }
        }
        int swapIdx = idx + (direction < 0 ? -1 : 1);
        if (idx >= 0 && swapIdx >= 0 && swapIdx < siblings.size()) {
            Topic current = siblings.get(idx);
            Topic adjacent = siblings.get(swapIdx);
            int tempOrder = current.getOrderIndex();
            current.setOrderIndex(adjacent.getOrderIndex());
            adjacent.setOrderIndex(tempOrder);
        }
        topicRepository.saveAll(siblings);
        return courseId;
    }

    @EvictAnalyticsCaches
    @Transactional
    public Long deleteTopic(Long topicId) {
        Topic topic = getTopic(topicId);
        Long courseId = topic.getModule().getCourse().getId();
        topicRepository.delete(topic);
        return courseId;
    }

    private String normalizeOptionalText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
