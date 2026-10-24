package com.placementcrm.backend.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.placementcrm.backend.dto.ApplicationResponse;
import com.placementcrm.backend.service.StudentJobService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/student/applications")
@RequiredArgsConstructor
public class StudentApplicationController {

    private final StudentJobService studentJobService;

    @GetMapping
    public List<ApplicationResponse> myApplications(Authentication authentication) {
        return studentJobService.myApplications(authentication.getName());
    }
}