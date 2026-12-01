package com.courseprogress.tracker.service;

import com.courseprogress.tracker.config.CacheConfig;
import com.courseprogress.tracker.dto.TimerView;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.StudySession;
import com.courseprogress.tracker.entity.StudySource;
import com.courseprogress.tracker.entity.TimerState;
import com.courseprogress.tracker.entity.TimerStatus;
import com.courseprogress.tracker.entity.Topic;
import com.courseprogress.tracker.exception.DomainValidationException;
import com.courseprogress.tracker.exception.ResourceNotFoundException;
import com.courseprogress.tracker.repository.CourseRepository;
import com.courseprogress.tracker.repository.StudySessionRepository;
import com.courseprogress.tracker.repository.TimerStateRepository;
import com.courseprogress.tracker.repository.TopicRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class StudyTimerService {

    private final TimerStateRepository timerStateRepository;
    private final StudySessionRepository sessionRepository;
    private final CourseRepository courseRepository;
    private final TopicRepository topicRepository;

    public StudyTimerService(
            TimerStateRepository timerStateRepository,
            StudySessionRepository sessionRepository,
            CourseRepository courseRepository,
            TopicRepository topicRepository
    ) {
        this.timerStateRepository = timerStateRepository;
        this.sessionRepository = sessionRepository;
        this.courseRepository = courseRepository;
        this.topicRepository = topicRepository;
    }

    /** Read-only: return current timer view (if any). */
    @Transactional(readOnly = true)
    public Optional<TimerView> getActiveTimer() {
        return timerStateRepository.findActiveWithDetails()
                .map(t -> toView(t, Instant.now()));
    }

    /** Start a new timer. Throws {@link IllegalStateException} if one is already active. */
    @Transactional
    public void startTimer(Long courseId, Long topicId) {
        // pessimistic check to prevent concurrent starts
        timerStateRepository.findActiveForUpdate().ifPresent(t -> {
            throw new IllegalStateException("Timer already active");
        });

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + courseId));

        Topic topic = null;
        if (topicId != null) {
            if (!topicRepository.existsByIdAndModuleCourseId(topicId, courseId)) {
                throw new DomainValidationException("topicId", "Topic does not belong to the selected course");
            }
            topic = topicRepository.findById(topicId)
                    .orElseThrow(() -> new ResourceNotFoundException("Topic not found: " + topicId));
        }

        Instant now = Instant.now();
        TimerState timer = new TimerState(TimerStatus.RUNNING, course, topic, now, 0L, now);
        timerStateRepository.save(timer);
    }

    /** Pause a running timer. No-op if already paused or no timer active. */
    @Transactional
    public void pauseTimer(Instant now) {
        timerStateRepository.findActiveForUpdate().ifPresent(timer -> {
            if (timer.getStatus() == TimerStatus.RUNNING) {
                long elapsed = secondsBetween(timer.getLastResumedAt(), now);
                timer.setAccumulatedSeconds(timer.getAccumulatedSeconds() + elapsed);
                timer.setStatus(TimerStatus.PAUSED);
                timer.setLastResumedAt(null);
            }
        });
    }

    /** Resume a paused timer. No-op if already running or no timer active. */
    @Transactional
    public void resumeTimer(Instant now) {
        timerStateRepository.findActiveForUpdate().ifPresent(timer -> {
            if (timer.getStatus() == TimerStatus.PAUSED) {
                timer.setStatus(TimerStatus.RUNNING);
                timer.setLastResumedAt(now);
            }
        });
    }

    /**
     * Stop the timer, create a StudySession, and delete the timer state.
     * Idempotent: if no active timer, does nothing (prevents duplicate sessions).
     */
    @CacheEvict(cacheNames = {CacheConfig.DASHBOARD_CACHE, CacheConfig.OVERALL_PROGRESS_CACHE}, allEntries = true)
    @Transactional
    public void stopTimer(Instant now) {
        Optional<TimerState> opt = timerStateRepository.findActiveForUpdate();
        if (opt.isEmpty()) {
            return; // idempotent — already stopped
        }
        TimerState timer = opt.get();

        long totalSeconds = computeElapsedSeconds(timer, now);
        if (totalSeconds < 1) {
            totalSeconds = 1; // ensure duration > 0 constraint
        }

        StudySession session = new StudySession(
                timer.getCourse(),
                timer.getTopic(),
                timer.getStartedAt(),
                totalSeconds,
                StudySource.TIMER,
                null
        );
        sessionRepository.save(session);
        timerStateRepository.delete(timer);
    }

    // ── helpers ─────────────────────────────────────────────────────────────

    public long computeElapsedSeconds(TimerState timer, Instant now) {
        if (timer.getStatus() == TimerStatus.RUNNING && timer.getLastResumedAt() != null) {
            return timer.getAccumulatedSeconds() + secondsBetween(timer.getLastResumedAt(), now);
        }
        return timer.getAccumulatedSeconds();
    }

    private static long secondsBetween(Instant from, Instant to) {
        long diff = to.getEpochSecond() - from.getEpochSecond();
        return Math.max(0, diff);
    }

    private TimerView toView(TimerState timer, Instant now) {
        long elapsed = computeElapsedSeconds(timer, now);
        return new TimerView(timer, elapsed, StudySessionService.formatDuration(elapsed));
    }
}
