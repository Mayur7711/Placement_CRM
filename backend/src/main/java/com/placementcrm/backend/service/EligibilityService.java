package com.placementcrm.backend.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.placementcrm.backend.dto.EligibilityResult;
import com.placementcrm.backend.entity.Job;
import com.placementcrm.backend.entity.StudentProfile;

@Service
public class EligibilityService {

    public EligibilityResult check(StudentProfile profile, Job job) {
        if (job.getMinCgpa() != null
                && (profile.getCgpa() == null || profile.getCgpa() < job.getMinCgpa())) {
            return new EligibilityResult(false, "Minimum CGPA required is " + job.getMinCgpa());
        }
        List<String> missing = missingSkills(profile.getSkills(), job.getRequiredSkills());
        if (!missing.isEmpty()) {
            return new EligibilityResult(false, "Missing required skills: " + String.join(", ", missing));
        }
        return new EligibilityResult(true, "You are eligible");
    }

    private List<String> missingSkills(String studentSkills, String requiredSkills) {
        List<String> missing = new ArrayList<>();
        if (requiredSkills == null || requiredSkills.isBlank()) {
            return missing;
        }
        Set<String> have = toSet(studentSkills);
        for (String required : requiredSkills.split(",")) {
            String skill = required.trim();
            if (!skill.isEmpty() && !have.contains(skill.toLowerCase())) {
                missing.add(skill);
            }
        }
        return missing;
    }

    private Set<String> toSet(String skills) {
        Set<String> set = new HashSet<>();
        if (skills == null) {
            return set;
        }
        for (String s : skills.split(",")) {
            String t = s.trim().toLowerCase();
            if (!t.isEmpty()) {
                set.add(t);
            }
        }
        return set;
    }
}
