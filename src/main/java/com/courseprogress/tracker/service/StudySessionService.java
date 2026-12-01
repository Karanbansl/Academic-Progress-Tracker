package com.courseprogress.tracker.service;

import com.courseprogress.tracker.config.CacheConfig;
import com.courseprogress.tracker.dto.ManualSessionForm;
import com.courseprogress.tracker.dto.StudySessionView;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.StudySession;
import com.courseprogress.tracker.entity.StudySource;
import com.courseprogress.tracker.entity.Topic;
import com.courseprogress.tracker.exception.DomainValidationException;
import com.courseprogress.tracker.exception.ResourceNotFoundException;
import com.courseprogress.tracker.repository.CourseRepository;
import com.courseprogress.tracker.repository.StudySessionRepository;
import com.courseprogress.tracker.repository.TopicRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class StudySessionService {

    private final StudySessionRepository sessionRepository;
    private final CourseRepository courseRepository;
    private final TopicRepository topicRepository;
    private final ZoneId zoneId;

    public StudySessionService(
            StudySessionRepository sessionRepository,
            CourseRepository courseRepository,
            TopicRepository topicRepository,
            @Value("${app.timezone:UTC}") String timezone
    ) {
        this.sessionRepository = sessionRepository;
        this.courseRepository = courseRepository;
        this.topicRepository = topicRepository;
        this.zoneId = ZoneId.of(timezone);
    }

    @CacheEvict(cacheNames = {CacheConfig.DASHBOARD_CACHE, CacheConfig.OVERALL_PROGRESS_CACHE}, allEntries = true)
    @Transactional
    public StudySession logManualSession(ManualSessionForm form) {
        if (form.getNotes() != null && form.getNotes().length() > 2000) {
            throw new DomainValidationException("notes", "Notes must not exceed 2000 characters");
        }

        Course course = courseRepository.findById(form.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + form.getCourseId()));

        Topic topic = null;
        if (form.getTopicId() != null) {
            if (!topicRepository.existsByIdAndModuleCourseId(form.getTopicId(), form.getCourseId())) {
                throw new DomainValidationException("topicId", "Topic does not belong to the selected course");
            }
            topic = topicRepository.findById(form.getTopicId())
                    .orElseThrow(() -> new ResourceNotFoundException("Topic not found: " + form.getTopicId()));
        }

        Instant startedAt = form.getStartedAt().atZone(zoneId).toInstant();
        long durationSeconds = (long) form.getDurationMinutes() * 60;

        StudySession session = new StudySession(course, topic, startedAt, durationSeconds, StudySource.MANUAL, form.getNotes());
        return sessionRepository.save(session);
    }

    @Transactional(readOnly = true)
    public List<StudySessionView> listSessions() {
        return sessionRepository.findAllWithCourseAndTopicOrderByStartedAtDesc()
                .stream()
                .map(s -> new StudySessionView(s, toLocal(s.getStartedAt()), formatDuration(s.getDurationSeconds())))
                .toList();
    }

    @CacheEvict(cacheNames = {CacheConfig.DASHBOARD_CACHE, CacheConfig.OVERALL_PROGRESS_CACHE}, allEntries = true)
    @Transactional
    public void deleteSession(Long id) {
        if (!sessionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Study session not found: " + id);
        }
        sessionRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public long sumTotalSeconds() {
        return sessionRepository.sumTotalDurationSeconds();
    }

    @Transactional(readOnly = true)
    public List<Topic> listAllTopicsWithCourse() {
        return topicRepository.findAllWithModuleAndCourse();
    }

    // ── helpers ─────────────────────────────────────────────────────────────

    private LocalDateTime toLocal(Instant instant) {
        return instant.atZone(zoneId).toLocalDateTime();
    }

    public static String formatDuration(long totalSeconds) {
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        if (hours > 0) {
            return hours + "h " + minutes + "m";
        }
        return minutes + "m";
    }
}
