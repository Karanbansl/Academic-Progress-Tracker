package com.courseprogress.tracker.controller;

import com.courseprogress.tracker.dto.CourseForm;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.repository.CourseRepository;
import com.courseprogress.tracker.repository.LocalAccountRepository;
import com.courseprogress.tracker.repository.StudySessionRepository;
import com.courseprogress.tracker.repository.TimerStateRepository;
import com.courseprogress.tracker.security.JwtService;
import com.courseprogress.tracker.service.AuthService;
import com.courseprogress.tracker.service.CourseService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class StudyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TimerStateRepository timerStateRepository;

    @Autowired
    private StudySessionRepository sessionRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private LocalAccountRepository accountRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private JwtService jwtService;

    private Cookie authCookie;
    private Course course;

    @BeforeEach
    void setUp() {
        timerStateRepository.deleteAll();
        sessionRepository.deleteAll();
        courseRepository.deleteAll();
        accountRepository.deleteAll();

        authService.createInitialAccount("alice", "password123");
        authCookie = new Cookie(jwtService.getCookieName(), jwtService.generateToken("alice"));

        CourseForm cf = new CourseForm();
        cf.setName("Linear Algebra");
        course = courseService.createCourse(cf);
    }

    @Test
    void getStudyPage_rendersStudyTracker() throws Exception {
        mockMvc.perform(get("/study").cookie(authCookie))
                .andExpect(status().isOk())
                .andExpect(view().name("study/index"))
                .andExpect(model().attributeExists("sessions", "courses", "totalStudyTime"));
    }

    @Test
    void postManualSession_validData_redirectsAndPersists() throws Exception {
        mockMvc.perform(post("/study/manual")
                        .cookie(authCookie)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("courseId", course.getId().toString())
                        .param("startedAt", "2026-11-28T10:00")
                        .param("durationMinutes", "45")
                        .param("notes", "Matrix multiplication"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/study"));

        assertThat(sessionRepository.findAll()).hasSize(1);
    }

    @Test
    void postManualSession_invalidDuration_returnsFormErrors() throws Exception {
        mockMvc.perform(post("/study/manual")
                        .cookie(authCookie)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("courseId", course.getId().toString())
                        .param("startedAt", "2026-11-28T10:00")
                        .param("durationMinutes", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("study/index"))
                .andExpect(model().attributeHasFieldErrors("manualSessionForm", "durationMinutes"));

        assertThat(sessionRepository.findAll()).isEmpty();
    }

    @Test
    void timerStartPauseResumeStopFlow_createsSingleSession() throws Exception {
        mockMvc.perform(post("/study/timer/start")
                        .cookie(authCookie)
                        .with(csrf())
                        .param("courseId", course.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/study"));
        assertThat(timerStateRepository.findActiveWithDetails()).isPresent();

        mockMvc.perform(post("/study/timer/pause").cookie(authCookie).with(csrf()))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/study/timer/resume").cookie(authCookie).with(csrf()))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/study/timer/stop").cookie(authCookie).with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(timerStateRepository.findActiveWithDetails()).isEmpty();
        assertThat(sessionRepository.findAll()).hasSize(1);
    }
}
