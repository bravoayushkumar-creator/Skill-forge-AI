package com.skillforge.service;

import com.skillforge.dto.StudentProfileDto;
import com.skillforge.entity.StudentProfile;
import com.skillforge.entity.User;
import com.skillforge.repository.StudentProfileRepository;
import com.skillforge.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentProfileService {

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private UserRepository userRepository;

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current authenticated user not found."));
    }

    public StudentProfileDto getProfile() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Profile not found for the user."));
        return mapToDto(profile);
    }

    @Transactional
    public StudentProfileDto updateProfile(StudentProfileDto dto) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Profile not found for the user."));

        profile.setName(dto.getName());
        profile.setEducation(dto.getEducation());
        profile.setCollege(dto.getCollege());
        profile.setDegree(dto.getDegree());
        profile.setYear(dto.getYear());
        profile.setTargetCareer(dto.getTargetCareer());

        StudentProfile saved = studentProfileRepository.save(profile);
        return mapToDto(saved);
    }

    private StudentProfileDto mapToDto(StudentProfile profile) {
        return StudentProfileDto.builder()
                .name(profile.getName())
                .education(profile.getEducation())
                .college(profile.getCollege())
                .degree(profile.getDegree())
                .year(profile.getYear())
                .targetCareer(profile.getTargetCareer())
                .currentXp(profile.getCurrentXp())
                .currentLevel(profile.getCurrentLevel())
                .build();
    }
}
