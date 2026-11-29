package com.courseprogress.tracker.service;

import com.courseprogress.tracker.entity.LocalAccount;
import com.courseprogress.tracker.exception.SetupAlreadyCompletedException;
import com.courseprogress.tracker.repository.LocalAccountRepository;
import com.courseprogress.tracker.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final LocalAccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            LocalAccountRepository accountRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public boolean isSetupComplete() {
        return accountRepository.count() > 0;
    }

    @Transactional
    public LocalAccount createInitialAccount(String rawUsername, String rawPassword) {
        if (accountRepository.count() > 0) {
            throw new SetupAlreadyCompletedException("Initial account setup has already been completed.");
        }
        String normalizedUsername = rawUsername.trim();
        String passwordHash = passwordEncoder.encode(rawPassword);
        return accountRepository.save(new LocalAccount(normalizedUsername, passwordHash));
    }

    public String authenticateAndIssueToken(String rawUsername, String rawPassword) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(rawUsername.trim(), rawPassword)
        );
        return jwtService.generateToken(authentication.getName());
    }
}
