package com.example.learningplatform.dto;

import com.example.learningplatform.entity.Direction;

import java.util.List;

public record RoutePreviewDto(
        Direction direction,
        int totalBlocks,
        int estimatedHours,
        int estimatedWeeks,
        List<RouteItemDto> items,
        List<String> explanations
) {
}
