package com.placementcrm.backend.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.placementcrm.backend.dto.StudentDashboardResponse;
import com.placementcrm.backend.service.DashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/student/dashboard")
@RequiredArgsConstructor
public class StudentDashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public StudentDashboardResponse dashboard(Authentication authentication) {
        return dashboardService.studentDashboard(authentication.getName());
    }
}