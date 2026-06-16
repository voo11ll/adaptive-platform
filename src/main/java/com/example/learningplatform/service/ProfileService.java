package com.example.learningplatform.service;

import com.example.learningplatform.dto.ProfileRequest;
import com.example.learningplatform.entity.ProgressEventType;
import com.example.learningplatform.entity.UserProfile;
import com.example.learningplatform.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserProfileRepository userProfileRepository;
    private final ProgressEventService progressEventService;

    public UserProfile get(String userId) {
        return userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Profile not found for userId=" + userId));
    }

    public UserProfile save(String userId, ProfileRequest request) {
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseGet(UserProfile::new);
        Set<String> technologies = request.desiredTechnologies().stream()
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (technologies.isEmpty()) {
            throw new IllegalArgumentException("Укажите хотя бы одну технологию");
        }
        profile.setUserId(userId);
        profile.setCareerGoalId(request.careerGoalId());
        profile.setDirection(request.direction());
        profile.setDesiredTechnologies(technologies);
        profile.setCurrentLevel(request.currentLevel());
        profile.setProfessionalGoals(request.professionalGoals());
        profile.setPreferredFormat(request.preferredFormat());
        UserProfile saved = userProfileRepository.save(profile);
        progressEventService.record(saved.getUserId(), null, null, ProgressEventType.PROFILE_UPDATED, null, "Profile saved");
        return saved;
    }
}
