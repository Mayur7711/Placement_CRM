package com.placementcrm.backend.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.placementcrm.backend.dto.AdminDashboardResponse;
import com.placementcrm.backend.dto.NotificationResponse;
import com.placementcrm.backend.dto.StudentDashboardResponse;
import com.placementcrm.backend.entity.Application;
import com.placementcrm.backend.entity.Job;
import com.placementcrm.backend.entity.Notification;
import com.placementcrm.backend.entity.StudentProfile;
import com.placementcrm.backend.entity.User;
import com.placementcrm.backend.enums.ApplicationStatus;
import com.placementcrm.backend.enums.ApprovalStatus;
import com.placementcrm.backend.enums.JobStatus;
import com.placementcrm.backend.enums.PlacementStatus;
import com.placementcrm.backend.enums.Role;
import com.placementcrm.backend.exception.ResourceNotFoundException;
import com.placementcrm.backend.repository.ApplicationRepository;
import com.placementcrm.backend.repository.JobRepository;
import com.placementcrm.backend.repository.NotificationRepository;
import com.placementcrm.backend.repository.StudentProfileRepository;
import com.placementcrm.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final StudentProfileRepository profileRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final NotificationRepository notificationRepository;

    public StudentDashboardResponse studentDashboard(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        StudentProfile profile = profileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));

        List<Application> apps = applicationRepository.findByStudentIdOrderByAppliedAtDesc(user.getId());
        List<Notification> notes = notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        long openJobs = jobRepository
                .findByStatusAndLastDateGreaterThanEqualOrderByCreatedAtDesc(JobStatus.OPEN, LocalDate.now())
                .size();

        return new StudentDashboardResponse(
                user.getFullName(),
                profile.getCompletionPercentage(),
                profile.getPlacementStatus().name(),
                profile.getPlacementRemark(),
                apps.size(),
                count(apps, ApplicationStatus.APPLIED),
                count(apps, ApplicationStatus.SHORTLISTED),
                count(apps, ApplicationStatus.SELECTED),
                count(apps, ApplicationStatus.REJECTED),
                notes.stream().filter(n -> !n.isSeen()).count(),
                openJobs,
                notes.stream().limit(5).map(NotificationResponse::from).toList());
    }

    public AdminDashboardResponse adminDashboard() {
        long pendingRegistrations = userRepository
                .findByRoleAndRegistrationStatus(Role.STUDENT, ApprovalStatus.PENDING).size();
        long pendingPlacements = profileRepository.findByPlacementStatus(PlacementStatus.PENDING).size();
        List<Job> jobs = jobRepository.findAll();
        long openJobs = jobs.stream().filter(j -> j.getStatus() == JobStatus.OPEN).count();
        List<Application> apps = applicationRepository.findAll();

        return new AdminDashboardResponse(
                pendingRegistrations, pendingPlacements, openJobs, jobs.size(), apps.size(),
                count(apps, ApplicationStatus.SHORTLISTED),
                count(apps, ApplicationStatus.SELECTED));
    }

    private long count(List<Application> apps, ApplicationStatus status) {
        return apps.stream().filter(a -> a.getStatus() == status).count();
    }
}

