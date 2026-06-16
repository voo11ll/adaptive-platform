package com.example.learningplatform.dto;

import java.util.List;

public record WeeklyPlanItemDto(
        int weekNumber,
        int plannedHours,
        List<RouteItemDto> items
) {
}
