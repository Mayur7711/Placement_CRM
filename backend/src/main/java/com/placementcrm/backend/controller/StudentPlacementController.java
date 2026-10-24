package com.placementcrm.backend.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.placementcrm.backend.dto.PlacementResponse;
import com.placementcrm.backend.service.PlacementService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/student/placement")
@RequiredArgsConstructor
public class StudentPlacementController {

    private final PlacementService placementService;

    @GetMapping
    public PlacementResponse myStatus(Authentication authentication) {
        return placementService.getMyStatus(authentication.getName());
    }

    @PostMapping("/register")
    public PlacementResponse register(Authentication authentication) {
        return placementService.register(authentication.getName());
    }
}
