package com.placementcrm.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.placementcrm.backend.entity.StudentProfile;
import com.placementcrm.backend.enums.PlacementStatus;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {
    Optional<StudentProfile> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
    List<StudentProfile> findByPlacementStatus(PlacementStatus placementStatus);
}