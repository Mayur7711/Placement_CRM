package com.placementcrm.backend.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.placementcrm.backend.enums.JobStatus;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "jobs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String company;

    @Column(length = 3000)
    private String description;

    private String location;
    private Double salaryPackage;
    private Double minCgpa;

    @Column(length = 1000)
    private String requiredSkills;

    private Integer vacancies;
    private LocalDate lastDate;

    @Enumerated(EnumType.STRING)
    private JobStatus status = JobStatus.DRAFT;

    private LocalDateTime createdAt = LocalDateTime.now();
}