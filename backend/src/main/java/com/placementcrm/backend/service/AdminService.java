package com.placementcrm.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placementcrm.backend.dto.RegistrationResponse;
import com.placementcrm.backend.entity.StudentProfile;
import com.placementcrm.backend.entity.User;
import com.placementcrm.backend.enums.ApprovalStatus;
import com.placementcrm.backend.enums.Role;
import com.placementcrm.backend.exception.ResourceNotFoundException;
import com.placementcrm.backend.repository.StudentProfileRepository;
import com.placementcrm.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final NotificationService notificationService;

    public List<RegistrationResponse> getRegistrations(ApprovalStatus status) {
        return userRepository.findByRoleAndRegistrationStatus(Role.STUDENT, status)
                .stream().map(RegistrationResponse::from).toList();
    }

    @Transactional
    public void approve(Long userId) {
        User user = getPendingStudent(userId);
        user.setRegistrationStatus(ApprovalStatus.APPROVED);
        user.setRejectionRemark(null);
        userRepository.save(user);

        if (!studentProfileRepository.existsByUserId(userId)) {
            StudentProfile profile = new StudentProfile();
            profile.setUser(user);
            studentProfileRepository.save(profile);
        }

        notificationService.notifyUser(user, "Your registration has been approved. You can now log in.");
    }

    @Transactional
    public void reject(Long userId, String remark) {
        User user = getPendingStudent(userId);
        user.setRegistrationStatus(ApprovalStatus.REJECTED);
        user.setRejectionRemark(remark);
        userRepository.save(user);

        notificationService.notifyUser(user, "Your registration was rejected. Reason: " + remark);
    }

    private User getPendingStudent(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() != Role.STUDENT) {
            throw new IllegalArgumentException("Only student registrations can be reviewed");
        }
        if (user.getRegistrationStatus() != ApprovalStatus.PENDING) {
            throw new IllegalArgumentException("This registration is already " + user.getRegistrationStatus());
        }
        return user;
    }
}