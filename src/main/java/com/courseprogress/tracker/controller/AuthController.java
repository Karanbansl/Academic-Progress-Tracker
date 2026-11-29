package com.courseprogress.tracker.controller;

import com.courseprogress.tracker.dto.LoginForm;
import com.courseprogress.tracker.dto.SetupForm;
import com.courseprogress.tracker.exception.SetupAlreadyCompletedException;
import com.courseprogress.tracker.security.JwtService;
import com.courseprogress.tracker.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @GetMapping("/setup")
    public String showSetup(Model model) {
        if (authService.isSetupComplete()) {
            return "redirect:/login";
        }
        model.addAttribute("setupForm", new SetupForm());
        return "setup";
    }

    @PostMapping("/setup")
    public String processSetup(
            @Valid @ModelAttribute("setupForm") SetupForm setupForm,
            BindingResult bindingResult
    ) {
        if (authService.isSetupComplete()) {
            return "redirect:/login";
        }
        if (!setupForm.getPassword().equals(setupForm.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", "Passwords do not match");
        }
        if (bindingResult.hasErrors()) {
            setupForm.setPassword("");
            setupForm.setConfirmPassword("");
            return "setup";
        }
        try {
            authService.createInitialAccount(setupForm.getUsername(), setupForm.getPassword());
        } catch (SetupAlreadyCompletedException ex) {
            return "redirect:/login";
        }
        return "redirect:/login?setupSuccess";
    }

    @GetMapping("/login")
    public String showLogin(Authentication authentication, Model model) {
        if (!authService.isSetupComplete()) {
            return "redirect:/setup";
        }
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }
        model.addAttribute("loginForm", new LoginForm());
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(
            @Valid @ModelAttribute("loginForm") LoginForm loginForm,
            BindingResult bindingResult,
            HttpServletResponse response,
            Model model
    ) {
        if (!authService.isSetupComplete()) {
            return "redirect:/setup";
        }
        if (bindingResult.hasErrors()) {
            loginForm.setPassword("");
            return "login";
        }
        try {
            String token = authService.authenticateAndIssueToken(loginForm.getUsername(), loginForm.getPassword());
            response.addHeader(HttpHeaders.SET_COOKIE, jwtService.createAuthCookie(token).toString());
            return "redirect:/";
        } catch (AuthenticationException ex) {
            loginForm.setPassword("");
            model.addAttribute("loginError", "Invalid username or password");
            return "login";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, jwtService.createClearAuthCookie().toString());
        return "redirect:/login?logout";
    }
}
