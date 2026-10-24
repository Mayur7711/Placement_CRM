package com.placementcrm.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class AdminDashboardResponse {
    private long pendingRegistrations;
    private long pendingPlacements;
    private long openJobs;
    private long totalJobs;
    private long totalApplications;
    private long shortlisted;
    private long selected;
}