package com.placementcrm.backend.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.placementcrm.backend.dto.JobRequest;
import com.placementcrm.backend.dto.JobResponse;
import com.placementcrm.backend.entity.Job;
import com.placementcrm.backend.enums.JobStatus;
import com.placementcrm.backend.exception.ResourceNotFoundException;
import com.placementcrm.backend.repository.ApplicationRepository;
import com.placementcrm.backend.repository.JobRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    public JobResponse create(JobRequest request) {
        validate(request);
        Job job = new Job();
        copyFields(job, request);
        job.setStatus(JobStatus.DRAFT);
        return toResponse(jobRepository.save(job));
    }

    public List<JobResponse> getAll() {
        return jobRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    public JobResponse getById(Long id) {
        return toResponse(find(id));
    }

    public JobResponse update(Long id, JobRequest request) {
        Job job = find(id);
        if (job.getStatus() == JobStatus.CLOSED) {
            throw new IllegalArgumentException("Closed jobs cannot be edited");
        }
        validate(request);
        copyFields(job, request);
        return toResponse(jobRepository.save(job));
    }

    public JobResponse publish(Long id) {
        Job job = find(id);
        if (job.getStatus() != JobStatus.DRAFT) {
            throw new IllegalArgumentException("Only draft jobs can be published");
        }
        job.setStatus(JobStatus.OPEN);
        return toResponse(jobRepository.save(job));
    }

    public JobResponse close(Long id) {
        Job job = find(id);
        if (job.getStatus() != JobStatus.OPEN) {
            throw new IllegalArgumentException("Only open jobs can be closed");
        }
        job.setStatus(JobStatus.CLOSED);
        return toResponse(jobRepository.save(job));
    }

    public void delete(Long id) {
        Job job = find(id);
        if (applicationRepository.existsByJobId(id)) {
            throw new IllegalArgumentException("This job has applications. Close it instead of deleting.");
        }
        jobRepository.delete(job);
    }

    private Job find(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
    }

    private void validate(JobRequest r) {
        if (r.getMinCgpa() != null && (r.getMinCgpa() < 0 || r.getMinCgpa() > 10)) {
            throw new IllegalArgumentException("Minimum CGPA must be between 0 and 10");
        }
        if (r.getSalaryPackage() != null && r.getSalaryPackage() < 0) {
            throw new IllegalArgumentException("Package cannot be negative");
        }
        if (r.getVacancies() < 1) {
            throw new IllegalArgumentException("Vacancies must be at least 1");
        }
        if (r.getLastDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Last date cannot be in the past");
        }
    }

    private void copyFields(Job job, JobRequest r) {
        job.setTitle(r.getTitle());
        job.setCompany(r.getCompany());
        job.setDescription(r.getDescription());
        job.setLocation(r.getLocation());
        job.setSalaryPackage(r.getSalaryPackage());
        job.setMinCgpa(r.getMinCgpa());
        job.setRequiredSkills(r.getRequiredSkills());
        job.setVacancies(r.getVacancies());
        job.setLastDate(r.getLastDate());
    }

    private JobResponse toResponse(Job job) {
        return JobResponse.from(job, applicationRepository.countByJobId(job.getId()));
    }
}