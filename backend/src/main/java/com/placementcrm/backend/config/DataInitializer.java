package com.placementcrm.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.placementcrm.backend.entity.User;
import com.placementcrm.backend.enums.ApprovalStatus;
import com.placementcrm.backend.enums.Role;
import com.placementcrm.backend.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner createAdmin(UserRepository userRepository,
                                  PasswordEncoder passwordEncoder,
                                  @Value("${app.admin.email}") String email,
                                  @Value("${app.admin.password}") String password) {
        return args -> {
            if (!userRepository.existsByEmail(email)) {
                User admin = new User();
                admin.setFullName("Placement Admin");
                admin.setEmail(email);
                admin.setPassword(passwordEncoder.encode(password));
                admin.setRole(Role.ADMIN);
                admin.setRegistrationStatus(ApprovalStatus.APPROVED);
                userRepository.save(admin);
            }
        };
    }
}