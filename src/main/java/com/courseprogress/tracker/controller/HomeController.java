package com.courseprogress.tracker.controller;

import com.courseprogress.tracker.dto.DashboardSummary;
import com.courseprogress.tracker.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final DashboardService dashboardService;

    public HomeController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/")
    public String index(Model model) {
        DashboardSummary dashboard = dashboardService.getDashboardSummary();
        model.addAttribute("appName", "Course Progress Tracking System");
        model.addAttribute("dashboard", dashboard);
        model.addAttribute("overallProgress", dashboard.overallProgress());
        return "index";
    }
}
