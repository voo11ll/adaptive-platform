package com.example.learningplatform.dto;

import java.util.List;

public record RouteExplanationDto(
        List<String> explanations,
        List<String> nextActions
) {
}
