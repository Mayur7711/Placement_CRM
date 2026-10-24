package com.placementcrm.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.placementcrm.backend.dto.ApplicationResponse;
import com.placementcrm.backend.dto.ApplyRequest;
import com.placementcrm.backend.dto.StudentJobResponse;
import com.placementcrm.backend.service.StudentJobService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/student/jobs")
@RequiredArgsConstructor
public class StudentJobController {

    private final StudentJobService studentJobService;

    @GetMapping
    public List<StudentJobResponse> search(Authentication authentication,
                                           @RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) String location,
                                           @RequestParam(required = false) String company,
                                           @RequestParam(required = false) Double minPackage) {
        return studentJobService.search(authentication.getName(), keyword, location, company, minPackage);
    }

    @GetMapping("/{id}")
    public StudentJobResponse details(@PathVariable Long id, Authentication authentication) {
        return studentJobService.getDetails(authentication.getName(), id);
    }

    @PostMapping("/{id}/apply")
    public ResponseEntity<ApplicationResponse> apply(@PathVariable Long id,
                                                     @Valid @RequestBody(required = false) ApplyRequest request,
                                                     Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentJobService.apply(authentication.getName(), id, request));
    }
}