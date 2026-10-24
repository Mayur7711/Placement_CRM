package com.placementcrm.backend.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.placementcrm.backend.entity.Job;
import com.placementcrm.backend.enums.JobStatus;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findAllByOrderByCreatedAtDesc();
    List<Job> findByStatusAndLastDateGreaterThanEqualOrderByCreatedAtDesc(JobStatus status, LocalDate date);
}