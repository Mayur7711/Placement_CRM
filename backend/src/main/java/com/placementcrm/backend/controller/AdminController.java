package com.placementcrm.backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.placementcrm.backend.dto.RegistrationResponse;
import com.placementcrm.backend.dto.RejectRequest;
import com.placementcrm.backend.enums.ApprovalStatus;
import com.placementcrm.backend.service.AdminService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/registrations")
    public List<RegistrationResponse> getRegistrations(
            @RequestParam(defaultValue = "PENDING") ApprovalStatus status) {
        return adminService.getRegistrations(status);
    }

    @PutMapping("/registrations/{id}/approve")
    public ResponseEntity<Map<String, String>> approve(@PathVariable Long id) {
        adminService.approve(id);
        return ResponseEntity.ok(Map.of("message", "Registration approved"));
    }

    @PutMapping("/registrations/{id}/reject")
    public ResponseEntity<Map<String, String>> reject(@PathVariable Long id,
                                                      @Valid @RequestBody RejectRequest request) {
        adminService.reject(id, request.getRemark());
        return ResponseEntity.ok(Map.of("message", "Registration rejected"));
    }
}