package com.placementcrm.backend.dto;

import java.time.LocalDateTime;

import com.placementcrm.backend.entity.User;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class RegistrationResponse {
    private Long id;
    private String fullName;
    private String email;
    private String status;
    private String rejectionRemark;
    private LocalDateTime createdAt;

    public static RegistrationResponse from(User u) {
        return new RegistrationResponse(u.getId(), u.getFullName(), u.getEmail(),
                u.getRegistrationStatus().name(), u.getRejectionRemark(), u.getCreatedAt());
    }
}