package com.courseprogress.tracker.controller;

import com.courseprogress.tracker.dto.CourseForm;
import com.courseprogress.tracker.repository.AcademicTaskRepository;
import com.courseprogress.tracker.repository.CourseRepository;
import com.courseprogress.tracker.repository.LocalAccountRepository;
import com.courseprogress.tracker.repository.StudySessionRepository;
import com.courseprogress.tracker.repository.WeeklyGoalRepository;
import com.courseprogress.tracker.security.JwtService;
import com.courseprogress.tracker.service.AuthService;
import com.courseprogress.tracker.service.CourseService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class HomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LocalAccountRepository accountRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private AcademicTaskRepository taskRepository;

    @Autowired
    private StudySessionRepository sessionRepository;

    @Autowired
    private WeeklyGoalRepository weeklyGoalRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private CacheManager cacheManager;

    private Cookie authCookie;

    @BeforeEach
    void setUp() {
        cacheManager.getCacheNames().forEach(name -> cacheManager.getCache(name).clear());
        weeklyGoalRepository.deleteAll();
        sessionRepository.deleteAll();
        taskRepository.deleteAll();
        courseRepository.deleteAll();
        accountRepository.deleteAll();

        authService.createInitialAccount("alice", "password123");
        authCookie = new Cookie(jwtService.getCookieName(), jwtService.generateToken("alice"));
    }

    @Test
    void getDashboard_withEmptyData_rendersCleanly() throws Exception {
        mockMvc.perform(get("/").cookie(authCookie))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("dashboard", "overallProgress"));
    }

    @Test
    void getDashboard_withCourseData_rendersAnalytics() throws Exception {
        CourseForm cf = new CourseForm();
        cf.setName("Compiler Design");
        courseService.createCourse(cf);

        mockMvc.perform(get("/").cookie(authCookie))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("dashboard"));
    }
}
