package com.example.learningplatform.controller;

import com.example.learningplatform.dto.ProfileRequest;
import com.example.learningplatform.entity.UserProfile;
import com.example.learningplatform.security.CurrentUserService;
import com.example.learningplatform.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final CurrentUserService currentUserService;

    @GetMapping("/me")
    public UserProfile getMe() {
        return profileService.get(currentUserService.currentUserId());
    }

    @PostMapping
    public UserProfile save(@Valid @RequestBody ProfileRequest request) {
        return profileService.save(currentUserService.currentUserId(), request);
    }
}
