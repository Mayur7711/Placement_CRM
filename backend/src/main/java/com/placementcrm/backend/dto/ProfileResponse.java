package com.placementcrm.backend.dto;

import java.time.LocalDate;

import com.placementcrm.backend.entity.StudentProfile;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class ProfileResponse {
    private String fullName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private String gender;
    private String address;
    private String college;
    private String course;
    private String branch;
    private Integer passingYear;
    private Double cgpa;
    private String skills;
    private boolean resumeUploaded;
    private Integer completionPercentage;
    private String placementStatus;
    private String placementRemark;

    public static ProfileResponse from(StudentProfile p) {
        return new ProfileResponse(
                p.getUser().getFullName(), p.getUser().getEmail(),
                p.getPhone(), p.getDateOfBirth(), p.getGender(), p.getAddress(),
                p.getCollege(), p.getCourse(), p.getBranch(), p.getPassingYear(),
                p.getCgpa(), p.getSkills(),
                p.getResumePath() != null,
                p.getCompletionPercentage(),
                p.getPlacementStatus().name(), p.getPlacementRemark());
    }
}
