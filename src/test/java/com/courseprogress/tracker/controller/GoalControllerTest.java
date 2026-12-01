package com.courseprogress.tracker.controller;

import com.courseprogress.tracker.repository.LocalAccountRepository;
import com.courseprogress.tracker.repository.WeeklyGoalRepository;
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
class GoalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WeeklyGoalRepository weeklyGoalRepository;

    @Autowired
    private LocalAccountRepository accountRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtService jwtService;

    private Cookie authCookie;

    @BeforeEach
    void setUp() {
        weeklyGoalRepository.deleteAll();
        accountRepository.deleteAll();
        authService.createInitialAccount("alice", "password123");
        authCookie = new Cookie(jwtService.getCookieName(), jwtService.generateToken("alice"));
    }

    @Test
    void getGoalsPage_rendersSummaryAndStreak() throws Exception {
        mockMvc.perform(get("/goals").cookie(authCookie))
                .andExpect(status().isOk())
                .andExpect(view().name("goals/index"))
                .andExpect(model().attributeExists("weeklySummary", "streakSummary", "weeklyGoalForm"));
    }

    @Test
    void postWeeklyGoal_validTarget_redirectsAndSaves() throws Exception {
        mockMvc.perform(post("/goals/weekly")
                        .cookie(authCookie)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("targetMinutes", "300"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/goals"));

        assertThat(weeklyGoalRepository.findAll()).hasSize(1);
        assertThat(weeklyGoalRepository.findAll().get(0).getTargetMinutes()).isEqualTo(300);
    }

    @Test
    void postWeeklyGoal_invalidTarget_returnsValidationErrors() throws Exception {
        mockMvc.perform(post("/goals/weekly")
                        .cookie(authCookie)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("targetMinutes", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("goals/index"))
                .andExpect(model().attributeHasFieldErrors("weeklyGoalForm", "targetMinutes"));

        assertThat(weeklyGoalRepository.findAll()).isEmpty();
    }
}
