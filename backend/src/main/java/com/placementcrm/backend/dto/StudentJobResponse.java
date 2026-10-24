package com.placementcrm.backend.dto;

import java.time.LocalDate;

import com.placementcrm.backend.entity.Job;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class StudentJobResponse {
    private Long id;
    private String title;
    private String company;
    private String description;
    private String location;
    private Double salaryPackage;
    private Double minCgpa;
    private String requiredSkills;
    private Integer vacancies;
    private LocalDate lastDate;
    private boolean eligible;
    private String eligibilityMessage;
    private boolean alreadyApplied;

    public static StudentJobResponse from(Job j, EligibilityResult r, boolean alreadyApplied) {
        return new StudentJobResponse(j.getId(), j.getTitle(), j.getCompany(), j.getDescription(),
                j.getLocation(), j.getSalaryPackage(), j.getMinCgpa(), j.getRequiredSkills(),
                j.getVacancies(), j.getLastDate(), r.eligible(), r.message(), alreadyApplied);
    }
}
