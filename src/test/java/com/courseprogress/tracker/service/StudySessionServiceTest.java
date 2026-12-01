package com.courseprogress.tracker.service;

import com.courseprogress.tracker.dto.CourseForm;
import com.courseprogress.tracker.dto.ManualSessionForm;
import com.courseprogress.tracker.dto.ModuleForm;
import com.courseprogress.tracker.dto.StudySessionView;
import com.courseprogress.tracker.dto.TopicForm;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.entity.CourseModule;
import com.courseprogress.tracker.entity.StudySession;
import com.courseprogress.tracker.entity.StudySource;
import com.courseprogress.tracker.entity.Topic;
import com.courseprogress.tracker.exception.DomainValidationException;
import com.courseprogress.tracker.repository.CourseRepository;
import com.courseprogress.tracker.repository.StudySessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class StudySessionServiceTest {

    @Autowired
    private StudySessionService sessionService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private ModuleService moduleService;

    @Autowired
    private TopicService topicService;

    @Autowired
    private StudySessionRepository sessionRepository;

    @Autowired
    private CourseRepository courseRepository;

    private Course courseA;
    private Topic topicA;
    private Topic topicB;

    @BeforeEach
    void setUp() {
        sessionRepository.deleteAll();
        courseRepository.deleteAll();

        CourseForm cfA = new CourseForm();
        cfA.setName("Operating Systems");
        courseA = courseService.createCourse(cfA);

        ModuleForm mfA = new ModuleForm();
        mfA.setTitle("Processes");
        CourseModule modA = moduleService.createModule(courseA.getId(), mfA);

        TopicForm tfA = new TopicForm();
        tfA.setTitle("Scheduling");
        topicA = topicService.createTopic(modA.getId(), tfA);

        CourseForm cfB = new CourseForm();
        cfB.setName("Networks");
        Course courseB = courseService.createCourse(cfB);

        ModuleForm mfB = new ModuleForm();
        mfB.setTitle("Transport");
        CourseModule modB = moduleService.createModule(courseB.getId(), mfB);

        TopicForm tfB = new TopicForm();
        tfB.setTitle("TCP");
        topicB = topicService.createTopic(modB.getId(), tfB);
    }

    @Test
    void logManualSession_persistsSessionAndUpdatesTotals() {
        ManualSessionForm form = new ManualSessionForm();
        form.setCourseId(courseA.getId());
        form.setTopicId(topicA.getId());
        form.setStartedAt(LocalDateTime.of(2026, 11, 20, 14, 30));
        form.setDurationMinutes(90);
        form.setNotes("Reviewed CPU scheduling algorithms");

        StudySession saved = sessionService.logManualSession(form);
        assertThat(saved.getDurationSeconds()).isEqualTo(5400);
        assertThat(saved.getSource()).isEqualTo(StudySource.MANUAL);

        List<StudySessionView> list = sessionService.listSessions();
        assertThat(list).hasSize(1);
        assertThat(list.get(0).formattedDuration()).isEqualTo("1h 30m");
        assertThat(sessionService.sumTotalSeconds()).isEqualTo(5400);

        sessionService.deleteSession(saved.getId());
        assertThat(sessionService.listSessions()).isEmpty();
        assertThat(sessionService.sumTotalSeconds()).isZero();
    }

    @Test
    void logManualSession_topicFromDifferentCourse_throwsDomainValidationException() {
        ManualSessionForm form = new ManualSessionForm();
        form.setCourseId(courseA.getId());
        form.setTopicId(topicB.getId());
        form.setStartedAt(LocalDateTime.of(2026, 11, 20, 14, 30));
        form.setDurationMinutes(30);

        assertThatThrownBy(() -> sessionService.logManualSession(form))
                .isInstanceOf(DomainValidationException.class);
    }
}
