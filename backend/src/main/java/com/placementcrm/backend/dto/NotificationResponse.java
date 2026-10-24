package com.placementcrm.backend.dto;

import java.time.LocalDateTime;

import com.placementcrm.backend.entity.Notification;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter @AllArgsConstructor
public class NotificationResponse {
    private Long id;
    private String message;
    private boolean seen;
    private LocalDateTime createdAt;

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(), n.getMessage(), n.isSeen(), n.getCreatedAt());
    }
}