package com.courseprogress.tracker.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class JwtServiceTest {

    @Autowired
    private JwtService jwtService;

    private String validToken;

    @BeforeEach
    void setUp() {
        validToken = jwtService.generateToken("testuser");
    }

    @Test
    void generateToken_returnsNonBlankString() {
        assertThat(validToken).isNotBlank();
    }

    @Test
    void extractValidUsername_fromValidToken_returnsUsername() {
        Optional<String> result = jwtService.extractValidUsername(validToken);
        assertThat(result).isPresent().contains("testuser");
    }

    @Test
    void extractValidUsername_fromBlankToken_returnsEmpty() {
        assertThat(jwtService.extractValidUsername("")).isEmpty();
        assertThat(jwtService.extractValidUsername(null)).isEmpty();
    }

    @Test
    void extractValidUsername_fromTamperedToken_returnsEmpty() {
        String tampered = validToken + "tampered";
        assertThat(jwtService.extractValidUsername(tampered)).isEmpty();
    }

    @Test
    void createAuthCookie_hasCookieName() {
        var cookie = jwtService.createAuthCookie(validToken);
        assertThat(cookie.getName()).isEqualTo(jwtService.getCookieName());
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.getValue()).isEqualTo(validToken);
    }

    @Test
    void createClearAuthCookie_hasMaxAgeZero() {
        var cookie = jwtService.createClearAuthCookie();
        assertThat(cookie.getMaxAge()).isEqualTo(java.time.Duration.ZERO);
        assertThat(cookie.getValue()).isEmpty();
    }
}
