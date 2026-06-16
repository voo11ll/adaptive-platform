package com.example.learningplatform.dto;

import java.util.List;

public record WeeklyPlanDto(
        int weeklyHours,
        int estimatedWeeks,
        List<WeeklyPlanItemDto> weeks
) {
}
