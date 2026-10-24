package com.placementcrm.backend.dto;

import com.placementcrm.backend.entity.StudentProfile;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class PlacementResponse {
    private Long profileId;
    private String fullName;
    private String email;
    private String college;
    private String branch;
    private Double cgpa;
    private String skills;
    private Integer completionPercentage;
    private boolean resumeUploaded;
    private String placementStatus;
    private String placementRemark;

    public static PlacementResponse from(StudentProfile p) {
        return new PlacementResponse(p.getId(), p.getUser().getFullName(), p.getUser().getEmail(),
                p.getCollege(), p.getBranch(), p.getCgpa(), p.getSkills(),
                p.getCompletionPercentage(), p.getResumePath() != null,
                p.getPlacementStatus().name(), p.getPlacementRemark());
    }
}