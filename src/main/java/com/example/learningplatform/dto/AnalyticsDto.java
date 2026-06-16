package com.example.learningplatform.dto;

import java.util.List;

public record AnalyticsDto(
        String userId,
        int completionPercent,
        double averageAssessmentScore,
        RouteItemDto currentItem,
        long completedBlocks,
        int totalBlocks,
        long remainingBlocks,
        int estimatedWeeksLeft,
        List<String> strongTopics,
        List<String> weakTopics,
        List<String> nextActions,
        List<Integer> scoreDynamics,
        List<String> routeHistory
) {
}
