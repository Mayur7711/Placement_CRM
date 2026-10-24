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

import com.placementcrm.backend.dto.PlacementResponse;
import com.placementcrm.backend.dto.RejectRequest;
import com.placementcrm.backend.enums.PlacementStatus;
import com.placementcrm.backend.service.PlacementService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/placements")
@RequiredArgsConstructor
public class AdminPlacementController {

    private final PlacementService placementService;

    @GetMapping
    public List<PlacementResponse> list(@RequestParam(defaultValue = "PENDING") PlacementStatus status) {
        return placementService.getByStatus(status);
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<Map<String, String>> approve(@PathVariable Long id) {
        placementService.approve(id);
        return ResponseEntity.ok(Map.of("message", "Placement registration approved"));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<Map<String, String>> reject(@PathVariable Long id,
                                                      @Valid @RequestBody RejectRequest request) {
        placementService.reject(id, request.getRemark());
        return ResponseEntity.ok(Map.of("message", "Placement registration rejected"));
    }
}