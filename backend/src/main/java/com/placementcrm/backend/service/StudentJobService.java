package com.placementcrm.backend.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placementcrm.backend.dto.ApplicationResponse;
import com.placementcrm.backend.dto.ApplyRequest;
import com.placementcrm.backend.dto.EligibilityResult;
import com.placementcrm.backend.dto.StudentJobResponse;
import com.placementcrm.backend.entity.Application;
import com.placementcrm.backend.entity.Job;
import com.placementcrm.backend.entity.StudentProfile;
import com.placementcrm.backend.entity.User;
import com.placementcrm.backend.enums.JobStatus;
import com.placementcrm.backend.enums.PlacementStatus;
import com.placementcrm.backend.exception.ResourceNotFoundException;
import com.placementcrm.backend.repository.ApplicationRepository;
import com.placementcrm.backend.repository.JobRepository;
import com.placementcrm.backend.repository.StudentProfileRepository;
import com.placementcrm.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudentJobService {

    private final UserRepository userRepository;
    private final StudentProfileRepository profileRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final EligibilityService eligibilityService;
    private final NotificationService notificationService;

    public List<StudentJobResponse> search(String email, String keyword, String location,
                                           String company, Double minPackage) {
        StudentProfile profile = approvedProfile(email);
        return jobRepository
                .findByStatusAndLastDateGreaterThanEqualOrderByCreatedAtDesc(JobStatus.OPEN, LocalDate.now())
                .stream()
                .filter(j -> contains(j.getTitle() + " " + j.getCompany() + " "
                        + nullSafe(j.getRequiredSkills()) + " " + nullSafe(j.getDescription()), keyword))
                .filter(j -> contains(j.getLocation(), location))
                .filter(j -> contains(j.getCompany(), company))
                .filter(j -> minPackage == null
                        || (j.getSalaryPackage() != null && j.getSalaryPackage() >= minPackage))
                .map(j -> toResponse(j, profile))
                .toList();
    }

    public StudentJobResponse getDetails(String email, Long jobId) {
        StudentProfile profile = approvedProfile(email);
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        if (job.getStatus() != JobStatus.OPEN) {
            throw new ResourceNotFoundException("Job not found");
        }
        return toResponse(job, profile);
    }

    @Transactional
    public ApplicationResponse apply(String email, Long jobId, ApplyRequest request) {
        StudentProfile profile = approvedProfile(email);
        User student = profile.getUser();
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (job.getStatus() != JobStatus.OPEN || job.getLastDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("This job is no longer accepting applications");
        }
        if (applicationRepository.existsByStudentIdAndJobId(student.getId(), jobId)) {
            throw new IllegalArgumentException("You have already applied for this job");
        }
        EligibilityResult result = eligibilityService.check(profile, job);
        if (!result.eligible()) {
            throw new IllegalArgumentException("You are not eligible: " + result.message());
        }

        Application application = new Application();
        application.setStudent(student);
        application.setJob(job);
        application.setCoverNote(request == null ? null : request.getCoverNote());
        applicationRepository.save(application);

        notificationService.notifyUser(student,
                "You applied for " + job.getTitle() + " at " + job.getCompany());
        return ApplicationResponse.from(application);
    }

    public List<ApplicationResponse> myApplications(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return applicationRepository.findByStudentIdOrderByAppliedAtDesc(user.getId())
                .stream().map(ApplicationResponse::from).toList();
    }

    private StudentProfile approvedProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        StudentProfile profile = profileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
        if (profile.getPlacementStatus() != PlacementStatus.APPROVED) {
            throw new IllegalArgumentException(
                    "Your placement registration must be approved before you can view or apply to jobs");
        }
        return profile;
    }

    private StudentJobResponse toResponse(Job job, StudentProfile profile) {
        EligibilityResult result = eligibilityService.check(profile, job);
        boolean applied = applicationRepository
                .existsByStudentIdAndJobId(profile.getUser().getId(), job.getId());
        return StudentJobResponse.from(job, result, applied);
    }

    private boolean contains(String value, String filter) {
        if (filter == null || filter.isBlank()) {
            return true;
        }
        return value != null && value.toLowerCase().contains(filter.trim().toLowerCase());
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }
}