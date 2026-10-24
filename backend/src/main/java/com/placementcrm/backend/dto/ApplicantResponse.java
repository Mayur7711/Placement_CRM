package com.placementcrm.backend.dto;

import java.time.LocalDateTime;

import com.placementcrm.backend.entity.Application;
import com.placementcrm.backend.entity.StudentProfile;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class ApplicantResponse {
    private Long applicationId;
    private String fullName;
    private String email;
    private String phone;
    private String college;
    private Double cgpa;
    private String skills;
    private boolean resumeUploaded;
    private String status;
    private LocalDateTime appliedAt;
    private String coverNote;

    public static ApplicantResponse from(Application a, StudentProfile p) {
        return new ApplicantResponse(a.getId(), a.getStudent().getFullName(), a.getStudent().getEmail(),
                p == null ? null : p.getPhone(),
                p == null ? null : p.getCollege(),
                p == null ? null : p.getCgpa(),
                p == null ? null : p.getSkills(),
                p != null && p.getResumePath() != null,
                a.getStatus().name(), a.getAppliedAt(), a.getCoverNote());
    }
}