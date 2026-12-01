package com.courseprogress.tracker.service;

import com.courseprogress.tracker.dto.CourseForm;
import com.courseprogress.tracker.dto.ModuleForm;
import com.courseprogress.tracker.dto.TimerView;
import com.courseprogress.tracker.dto.TopicForm;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.CourseModule;
import com.courseprogress.tracker.entity.StudySession;
import com.courseprogress.tracker.entity.StudySource;
import com.courseprogress.tracker.entity.TimerState;
import com.courseprogress.tracker.entity.TimerStatus;
import com.courseprogress.tracker.entity.Topic;
import com.courseprogress.tracker.exception.DomainValidationException;
import com.courseprogress.tracker.repository.CourseRepository;
import com.courseprogress.tracker.repository.StudySessionRepository;
import com.courseprogress.tracker.repository.TimerStateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class StudyTimerServiceTest {

    @Autowired
    private StudyTimerService timerService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private ModuleService moduleService;

    @Autowired
    private TopicService topicService;

    @Autowired
    private TimerStateRepository timerStateRepository;

    @Autowired
    private StudySessionRepository sessionRepository;

    @Autowired
    private CourseRepository courseRepository;

    private Course courseA;
    private Course courseB;
    private Topic topicB;

    @BeforeEach
    void setUp() {
        timerStateRepository.deleteAll();
        sessionRepository.deleteAll();
        courseRepository.deleteAll();

        CourseForm cfA = new CourseForm();
        cfA.setName("Algorithms");
        courseA = courseService.createCourse(cfA);

        CourseForm cfB = new CourseForm();
        cfB.setName("Databases");
        courseB = courseService.createCourse(cfB);

        ModuleForm mf = new ModuleForm();
        mf.setTitle("Indexing");
        CourseModule modB = moduleService.createModule(courseB.getId(), mf);

        TopicForm tf = new TopicForm();
        tf.setTitle("B-Trees");
        topicB = topicService.createTopic(modB.getId(), tf);
    }

    @Test
    void startPauseResumeStop_excludesPausedTimeAndSavesSingleSession() {
        timerService.startTimer(courseA.getId(), null);

        TimerState started = timerStateRepository.findActiveWithDetails().orElseThrow();
        Instant t0 = started.getLastResumedAt();

        // Pause after 120 seconds
        timerService.pauseTimer(t0.plusSeconds(120));
        TimerState paused = timerStateRepository.findActiveWithDetails().orElseThrow();
        assertThat(paused.getStatus()).isEqualTo(TimerStatus.PAUSED);
        assertThat(paused.getAccumulatedSeconds()).isEqualTo(120);
        assertThat(paused.getLastResumedAt()).isNull();

        // While paused for 300 seconds, elapsed remains 120
        assertThat(timerService.computeElapsedSeconds(paused, t0.plusSeconds(420))).isEqualTo(120);

        // Resume at t0 + 420, then stop at t0 + 500 (+80s)
        timerService.resumeTimer(t0.plusSeconds(420));
        timerService.stopTimer(t0.plusSeconds(500));

        assertThat(timerStateRepository.findActiveWithDetails()).isEmpty();
        List<StudySession> sessions = sessionRepository.findAll();
        assertThat(sessions).hasSize(1);
        assertThat(sessions.get(0).getDurationSeconds()).isEqualTo(200);
        assertThat(sessions.get(0).getSource()).isEqualTo(StudySource.TIMER);
    }

    @Test
    void stopTimer_repeatedCallsAreIdempotentAndDoNotDuplicate() {
        timerService.startTimer(courseA.getId(), null);
        TimerState started = timerStateRepository.findActiveWithDetails().orElseThrow();
        Instant stopAt = started.getLastResumedAt().plusSeconds(60);

        timerService.stopTimer(stopAt);
        timerService.stopTimer(stopAt.plusSeconds(10));

        assertThat(sessionRepository.findAll()).hasSize(1);
    }

    @Test
    void startTimer_whenAlreadyActive_throwsIllegalStateException() {
        timerService.startTimer(courseA.getId(), null);

        assertThatThrownBy(() -> timerService.startTimer(courseB.getId(), null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already active");
    }

    @Test
    void startTimer_withTopicFromAnotherCourse_throwsDomainValidationException() {
        assertThatThrownBy(() -> timerService.startTimer(courseA.getId(), topicB.getId()))
                .isInstanceOf(DomainValidationException.class);
    }

    @Test
    void getActiveTimer_returnsPersistedTimerView() {
        timerService.startTimer(courseB.getId(), topicB.getId());

        Optional<TimerView> active = timerService.getActiveTimer();
        assertThat(active).isPresent();
        assertThat(active.get().timerState().getCourse().getId()).isEqualTo(courseB.getId());
        assertThat(active.get().timerState().getTopic().getId()).isEqualTo(topicB.getId());
    }
}
