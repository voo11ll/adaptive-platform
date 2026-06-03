package com.example.learningplatform.dto;

import com.example.learningplatform.entity.TopicMasteryStatus;

public record DiagnosticTopicResultDto(
        String topicId,
        String topicTitle,
        Integer score,
        TopicMasteryStatus status
) {
}
