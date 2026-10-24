package com.placementcrm.backend.service;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.placementcrm.backend.dto.ApplicantResponse;
import com.placementcrm.backend.entity.Application;
import com.placementcrm.backend.entity.StudentProfile;
import com.placementcrm.backend.enums.ApplicationStatus;
import com.placementcrm.backend.exception.ResourceNotFoundException;
import com.placementcrm.backend.repository.ApplicationRepository;
import com.placementcrm.backend.repository.JobRepository;
import com.placementcrm.backend.repository.StudentProfileRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ApplicantService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final StudentProfileRepository profileRepository;
    private final NotificationService notificationService;
    private final FileStorageService fileStorageService;

    public List<ApplicantResponse> getApplicants(Long jobId) {
        if (!jobRepository.existsById(jobId)) {
            throw new ResourceNotFoundException("Job not found");
        }
        return applicationRepository.findByJobIdOrderByAppliedAtDesc(jobId)
                .stream()
                .map(a -> ApplicantResponse.from(a,
                        profileRepository.findByUserId(a.getStudent().getId()).orElse(null)))
                .toList();
    }

    @Transactional
    public void updateStatus(Long applicationId, ApplicationStatus status) {
        if (status == ApplicationStatus.APPLIED) {
            throw new IllegalArgumentException("Choose SHORTLISTED, REJECTED or SELECTED");
        }
        Application application = find(applicationId);
        application.setStatus(status);
        applicationRepository.save(application);

        notificationService.notifyUser(application.getStudent(),
                "Your application for " + application.getJob().getTitle()
                        + " at " + application.getJob().getCompany() + " is now " + status.name());
    }

    public Resource getResume(Long applicationId) {
        Application application = find(applicationId);
        StudentProfile profile = profileRepository.findByUserId(application.getStudent().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
        if (profile.getResumePath() == null) {
            throw new ResourceNotFoundException("Resume not uploaded");
        }
        return fileStorageService.load(profile.getResumePath());
    }

    private Application find(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
    }
}
