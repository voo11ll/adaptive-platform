package com.example.learningplatform.dto;

import java.util.List;

public record AnalyticsDto(
        String userId,
        int completionPercent,
        double averageAssessmentScore,
        RouteItemDto currentItem,
        List<Integer> scoreDynamics,
        List<String> routeHistory
) {
}
