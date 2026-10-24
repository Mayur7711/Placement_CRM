package com.placementcrm.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.placementcrm.backend.dto.ApplicantResponse;
import com.placementcrm.backend.dto.StatusUpdateRequest;
import com.placementcrm.backend.service.ApplicantService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminApplicantController {

    private final ApplicantService applicantService;

    @GetMapping("/jobs/{jobId}/applicants")
    public List<ApplicantResponse> applicants(@PathVariable Long jobId) {
        return applicantService.getApplicants(jobId);
    }

    @PutMapping("/applications/{id}/status")
    public ResponseEntity<Map<String, String>> updateStatus(@PathVariable Long id,
                                                            @Valid @RequestBody StatusUpdateRequest request) {
        applicantService.updateStatus(id, request.getStatus());
        return ResponseEntity.ok(Map.of("message", "Application status updated"));
    }

    @GetMapping("/applications/{id}/resume")
    public ResponseEntity<Resource> resume(@PathVariable Long id) {
        Resource resource = applicantService.getResume(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"resume.pdf\"")
                .body(resource);
    }
}