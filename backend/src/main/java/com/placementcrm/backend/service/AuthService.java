package com.placementcrm.backend.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.placementcrm.backend.dto.LoginRequest;
import com.placementcrm.backend.dto.LoginResponse;
import com.placementcrm.backend.entity.User;
import com.placementcrm.backend.enums.ApprovalStatus;
import com.placementcrm.backend.repository.UserRepository;
import com.placementcrm.backend.security.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        if (user.getRegistrationStatus() == ApprovalStatus.PENDING) {
            throw new IllegalArgumentException("Your registration is waiting for admin approval");
        }
        if (user.getRegistrationStatus() == ApprovalStatus.REJECTED) {
            throw new IllegalArgumentException("Your registration was rejected");
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        return new LoginResponse(token, user.getRole().name(), user.getFullName(), user.getEmail());
    }
}