package com.example.learningplatform.dto;

import com.example.learningplatform.entity.Difficulty;
import com.example.learningplatform.entity.Direction;

public record DiagnosticQuestionDto(
        String id,
        Direction direction,
        String topicId,
        String questionText,
        String optionsText,
        Difficulty difficulty
) {
}
