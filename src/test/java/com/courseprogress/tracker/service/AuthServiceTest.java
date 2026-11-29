package com.courseprogress.tracker.service;

import com.courseprogress.tracker.entity.LocalAccount;
import com.courseprogress.tracker.exception.SetupAlreadyCompletedException;
import com.courseprogress.tracker.repository.LocalAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private LocalAccountRepository accountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void isSetupComplete_whenNoAccount_returnsFalse() {
        accountRepository.deleteAll();
        assertThat(authService.isSetupComplete()).isFalse();
    }

    @Test
    void createInitialAccount_savesAccountWithHashedPassword() {
        accountRepository.deleteAll();
        LocalAccount account = authService.createInitialAccount("alice", "securePass1");

        assertThat(account.getId()).isNotNull();
        assertThat(account.getUsername()).isEqualTo("alice");
        assertThat(account.getPasswordHash()).doesNotStartWith("securePass1");
        assertThat(passwordEncoder.matches("securePass1", account.getPasswordHash())).isTrue();
    }

    @Test
    void createInitialAccount_whenAccountAlreadyExists_throwsException() {
        accountRepository.deleteAll();
        authService.createInitialAccount("alice", "securePass1");

        assertThatThrownBy(() -> authService.createInitialAccount("bob", "anotherPass1"))
                .isInstanceOf(SetupAlreadyCompletedException.class);
    }

    @Test
    void isSetupComplete_afterCreatingAccount_returnsTrue() {
        accountRepository.deleteAll();
        authService.createInitialAccount("alice", "securePass1");
        assertThat(authService.isSetupComplete()).isTrue();
    }

    @Test
    void createInitialAccount_normalizesUsernameByTrimming() {
        accountRepository.deleteAll();
        LocalAccount account = authService.createInitialAccount("  alice  ", "securePass1");
        assertThat(account.getUsername()).isEqualTo("alice");
    }
}
