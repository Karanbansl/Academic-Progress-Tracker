package com.courseprogress.tracker.controller;

import com.courseprogress.tracker.repository.LocalAccountRepository;
import com.courseprogress.tracker.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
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
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LocalAccountRepository accountRepository;

    @Autowired
    private AuthService authService;

    @BeforeEach
    void clearAccounts() {
        accountRepository.deleteAll();
    }

    // ---- Setup flow ----

    @Test
    void getSetup_whenNoAccount_returns200() throws Exception {
        mockMvc.perform(get("/setup"))
                .andExpect(status().isOk())
                .andExpect(view().name("setup"));
    }

    @Test
    void getSetup_whenAccountExists_redirectsToLogin() throws Exception {
        authService.createInitialAccount("alice", "securePass1");

        mockMvc.perform(get("/setup"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void postSetup_validData_createsAccountAndRedirectsToLogin() throws Exception {
        mockMvc.perform(post("/setup")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "alice")
                        .param("password", "securePass1")
                        .param("confirmPassword", "securePass1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?setupSuccess"));

        assertThat(accountRepository.count()).isEqualTo(1);
    }

    @Test
    void postSetup_passwordMismatch_showsError() throws Exception {
        mockMvc.perform(post("/setup")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "alice")
                        .param("password", "securePass1")
                        .param("confirmPassword", "wrongpass"))
                .andExpect(status().isOk())
                .andExpect(view().name("setup"))
                .andExpect(model().attributeHasFieldErrors("setupForm", "confirmPassword"));

        assertThat(accountRepository.count()).isEqualTo(0);
    }

    @Test
    void postSetup_shortPassword_showsValidationError() throws Exception {
        mockMvc.perform(post("/setup")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "alice")
                        .param("password", "short")
                        .param("confirmPassword", "short"))
                .andExpect(status().isOk())
                .andExpect(view().name("setup"))
                .andExpect(model().attributeHasFieldErrors("setupForm", "password"));
    }

    @Test
    void postSetup_whenAccountAlreadyExists_redirectsToLogin() throws Exception {
        authService.createInitialAccount("alice", "securePass1");

        mockMvc.perform(post("/setup")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "bob")
                        .param("password", "securePass1")
                        .param("confirmPassword", "securePass1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // ---- Login flow ----

    @Test
    void getLogin_whenNoAccount_redirectsToSetup() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/setup"));
    }

    @Test
    void getLogin_whenAccountExists_returns200() throws Exception {
        authService.createInitialAccount("alice", "securePass1");

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void postLogin_correctCredentials_setsJwtCookieAndRedirects() throws Exception {
        authService.createInitialAccount("alice", "securePass1");

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "alice")
                        .param("password", "securePass1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andExpect(header().exists("Set-Cookie"));
    }

    @Test
    void postLogin_wrongPassword_showsLoginError() throws Exception {
        authService.createInitialAccount("alice", "securePass1");

        mockMvc.perform(post("/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("username", "alice")
                        .param("password", "wrongpassword"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attributeExists("loginError"));
    }

    // ---- Protected route ----

    @Test
    void getDashboard_unauthenticated_redirectsToLogin() throws Exception {
        authService.createInitialAccount("alice", "securePass1");

        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection());
    }

    // ---- Logout ----

    @Test
    void postLogout_clearsCookieAndRedirects() throws Exception {
        // Account must exist so the entry point redirects to /login, not /setup
        authService.createInitialAccount("alice", "securePass1");

        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"))
                .andExpect(header().exists("Set-Cookie"));
    }
}
