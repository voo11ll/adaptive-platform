package com.example.learningplatform.dto;

import java.util.List;

public record ConstructorResponse(
        boolean success,
        List<String> warnings,
        RouteDto route
) {
}
