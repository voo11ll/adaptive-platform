package com.example.learningplatform.dto;

import com.example.learningplatform.entity.Direction;
import com.example.learningplatform.entity.SkillLevel;

import java.util.Set;

public record CareerGoalDto(
        String id,
        String title,
        Direction direction,
        String description,
        Set<String> technologies,
        SkillLevel recommendedLevel,
        Integer weeklyHoursHint
) {
}
