package com.placementcrm.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.placementcrm.backend.dto.ProfileRequest;
import com.placementcrm.backend.dto.ProfileResponse;
import com.placementcrm.backend.entity.StudentProfile;
import com.placementcrm.backend.entity.User;
import com.placementcrm.backend.exception.ResourceNotFoundException;
import com.placementcrm.backend.repository.StudentProfileRepository;
import com.placementcrm.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudentProfileService {

    private final UserRepository userRepository;
    private final StudentProfileRepository profileRepository;
    private final FileStorageService fileStorageService;

    public ProfileResponse getProfile(String email) {
        return ProfileResponse.from(findProfile(email));
    }

    @Transactional
    public ProfileResponse updateProfile(String email, ProfileRequest request) {
        if (request.getCgpa() != null && (request.getCgpa() < 0 || request.getCgpa() > 10)) {
            throw new IllegalArgumentException("CGPA must be between 0 and 10");
        }
        if (request.getPassingYear() != null
                && (request.getPassingYear() < 2000 || request.getPassingYear() > 2100)) {
            throw new IllegalArgumentException("Enter a valid passing year");
        }

        StudentProfile p = findProfile(email);
        p.setPhone(request.getPhone());
        p.setDateOfBirth(request.getDateOfBirth());
        p.setGender(request.getGender());
        p.setAddress(request.getAddress());
        p.setCollege(request.getCollege());
        p.setCourse(request.getCourse());
        p.setBranch(request.getBranch());
        p.setPassingYear(request.getPassingYear());
        p.setCgpa(request.getCgpa());
        p.setSkills(request.getSkills());
        p.setCompletionPercentage(calculateCompletion(p));

        return ProfileResponse.from(profileRepository.save(p));
    }

    @Transactional
    public ProfileResponse uploadResume(String email, MultipartFile file) {
        StudentProfile p = findProfile(email);
        p.setResumePath(fileStorageService.saveResume(p.getUser().getId(), file));
        p.setCompletionPercentage(calculateCompletion(p));
        return ProfileResponse.from(profileRepository.save(p));
    }

    private StudentProfile findProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return profileRepository.findByUserId(user.getId()).orElseGet(() -> {
            StudentProfile created = new StudentProfile();
            created.setUser(user);
            return profileRepository.save(created);
        });
    }

    // 11 items count towards completion: 10 profile fields + resume
    private int calculateCompletion(StudentProfile p) {
        int filled = 0;
        if (has(p.getPhone())) filled++;
        if (p.getDateOfBirth() != null) filled++;
        if (has(p.getGender())) filled++;
        if (has(p.getAddress())) filled++;
        if (has(p.getCollege())) filled++;
        if (has(p.getCourse())) filled++;
        if (has(p.getBranch())) filled++;
        if (p.getPassingYear() != null) filled++;
        if (p.getCgpa() != null) filled++;
        if (has(p.getSkills())) filled++;
        if (has(p.getResumePath())) filled++;
        return filled * 100 / 11;
    }

    private boolean has(String value) {
        return value != null && !value.isBlank();
    }
}