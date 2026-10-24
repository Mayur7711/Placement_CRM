package com.placementcrm.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placementcrm.backend.dto.PlacementResponse;
import com.placementcrm.backend.entity.StudentProfile;
import com.placementcrm.backend.entity.User;
import com.placementcrm.backend.enums.PlacementStatus;
import com.placementcrm.backend.exception.ResourceNotFoundException;
import com.placementcrm.backend.repository.StudentProfileRepository;
import com.placementcrm.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlacementService {

    private final UserRepository userRepository;
    private final StudentProfileRepository profileRepository;
    private final NotificationService notificationService;

    // ---------- student side ----------

    public PlacementResponse getMyStatus(String email) {
        return PlacementResponse.from(findMyProfile(email));
    }

    @Transactional
    public PlacementResponse register(String email) {
        StudentProfile p = findMyProfile(email);

        if (p.getCompletionPercentage() == null || p.getCompletionPercentage() < 100) {
            throw new IllegalArgumentException(
                    "Complete your profile to 100% (including resume) before registering for placement");
        }
        if (p.getPlacementStatus() == PlacementStatus.PENDING) {
            throw new IllegalArgumentException("Your placement registration is already pending");
        }
        if (p.getPlacementStatus() == PlacementStatus.APPROVED) {
            throw new IllegalArgumentException("You are already approved for placement");
        }

        p.setPlacementStatus(PlacementStatus.PENDING);
        p.setPlacementRemark(null);
        profileRepository.save(p);

        notificationService.notifyUser(p.getUser(),
                "Placement registration submitted. Waiting for admin approval.");
        return PlacementResponse.from(p);
    }

    // ---------- admin side ----------

    public List<PlacementResponse> getByStatus(PlacementStatus status) {
        return profileRepository.findByPlacementStatus(status)
                .stream().map(PlacementResponse::from).toList();
    }

    @Transactional
    public void approve(Long profileId) {
        StudentProfile p = getPendingProfile(profileId);
        p.setPlacementStatus(PlacementStatus.APPROVED);
        p.setPlacementRemark(null);
        profileRepository.save(p);

        notificationService.notifyUser(p.getUser(),
                "Your placement registration is approved. You can now view and apply to jobs.");
    }

    @Transactional
    public void reject(Long profileId, String remark) {
        StudentProfile p = getPendingProfile(profileId);
        p.setPlacementStatus(PlacementStatus.REJECTED);
        p.setPlacementRemark(remark);
        profileRepository.save(p);

        notificationService.notifyUser(p.getUser(),
                "Your placement registration was rejected. Reason: " + remark);
    }

    private StudentProfile getPendingProfile(Long profileId) {
        StudentProfile p = profileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        if (p.getPlacementStatus() != PlacementStatus.PENDING) {
            throw new IllegalArgumentException("This request is already " + p.getPlacementStatus());
        }
        return p;
    }

    private StudentProfile findMyProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return profileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
    }
}