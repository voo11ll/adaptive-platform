package com.example.learningplatform.controller;

import com.example.learningplatform.dto.AnalyticsDto;
import com.example.learningplatform.security.CurrentUserService;
import com.example.learningplatform.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final CurrentUserService currentUserService;

    @GetMapping("/me")
    public AnalyticsDto summary() {
        return analyticsService.summary(currentUserService.currentUserId());
    }
}
