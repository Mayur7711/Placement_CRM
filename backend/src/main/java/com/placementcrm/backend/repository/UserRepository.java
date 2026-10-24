package com.placementcrm.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.placementcrm.backend.entity.User;
import com.placementcrm.backend.enums.ApprovalStatus;
import com.placementcrm.backend.enums.Role;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByRoleAndRegistrationStatus(Role role, ApprovalStatus registrationStatus);
}