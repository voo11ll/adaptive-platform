package com.example.learningplatform.dto;

import java.util.List;

public record AssessmentResponse(
        String topicId,
        Integer score,
        String action,
        RouteDto route,
        List<String> addedTopicIds,
        List<String> recommendedMaterialIds
) {
}
