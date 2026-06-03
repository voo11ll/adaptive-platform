package com.example.learningplatform.dto;

import java.util.List;

public record DiagnosticResultDto(
        String diagnosticResultId,
        Integer totalScore,
        String routeId,
        List<DiagnosticTopicResultDto> topics
) {
}
