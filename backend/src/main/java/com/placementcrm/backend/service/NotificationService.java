package com.placementcrm.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.placementcrm.backend.dto.NotificationResponse;
import com.placementcrm.backend.entity.Notification;
import com.placementcrm.backend.entity.User;
import com.placementcrm.backend.exception.ResourceNotFoundException;
import com.placementcrm.backend.repository.NotificationRepository;
import com.placementcrm.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public void notifyUser(User user, String message) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setMessage(message);
        notificationRepository.save(notification);
    }

    public List<NotificationResponse> getMyNotifications(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(NotificationResponse::from).toList();
    }

    public void markAsRead(Long id, String email) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getUser().getEmail().equals(email)) {
            throw new ResourceNotFoundException("Notification not found");
        }
        notification.setSeen(true);
        notificationRepository.save(notification);
    }
}
