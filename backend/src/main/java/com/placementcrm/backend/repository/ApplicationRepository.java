package com.placementcrm.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.placementcrm.backend.entity.Application;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByJobId(Long jobId);
    long countByJobId(Long jobId);
    boolean existsByStudentIdAndJobId(Long studentId, Long jobId);
    List<Application> findByStudentIdOrderByAppliedAtDesc(Long studentId);
    List<Application> findByJobIdOrderByAppliedAtDesc(Long jobId);
}