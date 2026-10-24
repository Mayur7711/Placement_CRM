package com.placementcrm.backend.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class JobRequest {

    @NotBlank(message = "Job title is required")
    private String title;

    @NotBlank(message = "Company name is required")
    private String company;

    @Size(max = 3000, message = "Description is too long")
    private String description;

    private String location;
    private Double salaryPackage;
    private Double minCgpa;

    @Size(max = 1000, message = "Skills text is too long")
    private String requiredSkills;

    @NotNull(message = "Number of vacancies is required")
    private Integer vacancies;

    @NotNull(message = "Last date to apply is required")
    private LocalDate lastDate;
}
