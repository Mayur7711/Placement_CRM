package com.placementcrm.backend.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class ProfileRequest {

    @Pattern(regexp = "^$|^[6-9][0-9]{9}$", message = "Enter a valid 10-digit mobile number")
    private String phone;

    private LocalDate dateOfBirth;
    private String gender;

    @Size(max = 500, message = "Address is too long")
    private String address;

    private String college;
    private String course;
    private String branch;
    private Integer passingYear;
    private Double cgpa;

    @Size(max = 1000, message = "Skills text is too long")
    private String skills;
}