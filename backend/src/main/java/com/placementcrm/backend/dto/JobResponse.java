package com.placementcrm.backend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.placementcrm.backend.entity.Job;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class JobResponse {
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
    private String status;
    private LocalDateTime createdAt;
    private long applicantCount;

    public static JobResponse from(Job j, long applicantCount) {
        return new JobResponse(j.getId(), j.getTitle(), j.getCompany(), j.getDescription(),
                j.getLocation(), j.getSalaryPackage(), j.getMinCgpa(), j.getRequiredSkills(),
                j.getVacancies(), j.getLastDate(), j.getStatus().name(), j.getCreatedAt(),
                applicantCount);
    }
}