package com.placementcrm.backend.entity;
import java.time.LocalDateTime;

import com.placementcrm.backend.enums.ApprovalStatus;
import com.placementcrm.backend.enums.Role;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor

public class User {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @Column(nullable = false)
	    private String fullName;

	    @Column(nullable = false, unique = true)
	    private String email;

	    @Column(nullable = false)
	    private String password;

	    @Enumerated(EnumType.STRING)
	    @Column(nullable = false)
	    private Role role;

	    @Enumerated(EnumType.STRING)
	    @Column(nullable = false)
	    private ApprovalStatus registrationStatus = ApprovalStatus.PENDING;

	    private String rejectionRemark;

	    private LocalDateTime createdAt = LocalDateTime.now();
	
}
