package com.courseprogress.tracker.controller;

import com.courseprogress.tracker.repository.CourseRepository;
import com.courseprogress.tracker.repository.LocalAccountRepository;
import com.courseprogress.tracker.security.JwtService;
import com.courseprogress.tracker.service.AuthService;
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
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private LocalAccountRepository accountRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtService jwtService;

    private Cookie authCookie;

    @BeforeEach
    void setUp() {
        courseRepository.deleteAll();
        accountRepository.deleteAll();
        authService.createInitialAccount("alice", "securePass1");
        authCookie = new Cookie(jwtService.getCookieName(), jwtService.generateToken("alice"));
    }

    @Test
    void getCourses_unauthenticated_redirectsToLogin() throws Exception {
        mockMvc.perform(get("/courses"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void getCourses_authenticated_returns200() throws Exception {
        mockMvc.perform(get("/courses").cookie(authCookie))
                .andExpect(status().isOk())
                .andExpect(view().name("courses/list"));
    }

    @Test
    void postCourses_validData_createsCourseAndRedirects() throws Exception {
        mockMvc.perform(post("/courses")
                        .cookie(authCookie)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "Spring Boot")
                        .param("description", "Web dev")
                        .param("progressMode", "EQUAL"))
                .andExpect(status().is3xxRedirection());

        assertThat(courseRepository.count()).isEqualTo(1);
    }

    @Test
    void postCourses_blankName_showsValidationError() throws Exception {
        mockMvc.perform(post("/courses")
                        .cookie(authCookie)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "")
                        .param("progressMode", "EQUAL"))
                .andExpect(status().isOk())
                .andExpect(view().name("courses/list"))
                .andExpect(model().attributeHasFieldErrors("courseForm", "name"));

        assertThat(courseRepository.count()).isEqualTo(0);
    }

    @Test
    void getCourseDetail_missingId_returns404() throws Exception {
        mockMvc.perform(get("/courses/999999").cookie(authCookie))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"));
    }

    @Test
    void postCourses_authenticatedWithoutCsrf_returnsForbiddenNotDashboardRedirect() throws Exception {
        mockMvc.perform(post("/courses")
                        .cookie(authCookie)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("name", "Spring Boot")
                        .param("progressMode", "EQUAL"))
                .andExpect(status().isForbidden());
    }
}
