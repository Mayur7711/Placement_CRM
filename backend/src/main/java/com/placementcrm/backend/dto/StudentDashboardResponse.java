package com.placementcrm.backend.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class StudentDashboardResponse {
    private String fullName;
    private Integer completionPercentage;
    private String placementStatus;
    private String placementRemark;
    private long totalApplications;
    private long applied;
    private long shortlisted;
    private long selected;
    private long rejected;
    private long unreadNotifications;
    private long openJobs;
    private List<NotificationResponse> recentNotifications;
}