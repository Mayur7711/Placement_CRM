package com.placementcrm.backend.dto;

import java.time.LocalDateTime;

import com.placementcrm.backend.entity.Application;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class ApplicationResponse {
    private Long id;
    private Long jobId;
    private String jobTitle;
    private String company;
    private String location;
    private String status;
    private LocalDateTime appliedAt;
    private String coverNote;

    public static ApplicationResponse from(Application a) {
        return new ApplicationResponse(a.getId(), a.getJob().getId(), a.getJob().getTitle(),
                a.getJob().getCompany(), a.getJob().getLocation(), a.getStatus().name(),
                a.getAppliedAt(), a.getCoverNote());
    }
}