package com.courseprogress.tracker.controller;

import com.courseprogress.tracker.dto.CourseForm;
import com.courseprogress.tracker.entity.Course;
import com.courseprogress.tracker.repository.AcademicTaskRepository;
import com.courseprogress.tracker.repository.CourseRepository;
import com.courseprogress.tracker.repository.LocalAccountRepository;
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
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AcademicTaskRepository taskRepository;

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
        taskRepository.deleteAll();
        courseRepository.deleteAll();
        accountRepository.deleteAll();
        authService.createInitialAccount("alice", "securePass1");
        authCookie = new Cookie(jwtService.getCookieName(), jwtService.generateToken("alice"));

        CourseForm cf = new CourseForm();
        cf.setName("Java");
        course = courseService.createCourse(cf);
    }

    @Test
    void getTasks_unauthenticated_redirectsToLogin() throws Exception {
        mockMvc.perform(get("/tasks"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void getTasks_authenticated_returns200() throws Exception {
        mockMvc.perform(get("/tasks").cookie(authCookie))
                .andExpect(status().isOk())
                .andExpect(view().name("tasks/list"));
    }

    @Test
    void postTasks_validData_createsTaskAndRedirects() throws Exception {
        mockMvc.perform(post("/tasks")
                        .cookie(authCookie)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("courseId", course.getId().toString())
                        .param("title", "Midterm Exam")
                        .param("type", "EXAM")
                        .param("priority", "HIGH")
                        .param("status", "PENDING")
                        .param("dueAt", "2026-12-10T09:30"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tasks"));

        assertThat(taskRepository.count()).isEqualTo(1);
    }

    @Test
    void postTasks_invalidMarksPair_showsFieldError() throws Exception {
        mockMvc.perform(post("/tasks")
                        .cookie(authCookie)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("courseId", course.getId().toString())
                        .param("title", "Quiz 1")
                        .param("type", "QUIZ")
                        .param("priority", "LOW")
                        .param("status", "COMPLETED")
                        .param("dueAt", "2026-12-10T09:30")
                        .param("marksObtained", "8"))
                .andExpect(status().isOk())
                .andExpect(view().name("tasks/list"))
                .andExpect(model().attributeHasFieldErrors("taskForm", "maximumMarks"));

        assertThat(taskRepository.count()).isEqualTo(0);
    }

    @Test
    void getEditTask_missingId_returns404() throws Exception {
        mockMvc.perform(get("/tasks/999999/edit").cookie(authCookie))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"));
    }
}
