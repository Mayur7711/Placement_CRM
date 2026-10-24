package com.placementcrm.backend.entity;

import java.time.LocalDate;

import com.placementcrm.backend.enums.PlacementStatus;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "student_profiles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    private String phone;
    private LocalDate dateOfBirth;
    private String gender;
    private String address;
    private String college;
    private String course;
    private String branch;
    private Integer passingYear;
    private Double cgpa;

    @Column(length = 1000)
    private String skills;

    private String resumePath;
    private Integer completionPercentage = 0;

    @Enumerated(EnumType.STRING)
    private PlacementStatus placementStatus = PlacementStatus.NOT_REGISTERED;

    private String placementRemark;
}