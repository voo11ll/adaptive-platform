package com.example.learningplatform.dto;

import com.example.learningplatform.entity.RouteItemMode;
import com.example.learningplatform.entity.RouteItemSource;
import com.example.learningplatform.entity.RouteItemStatus;

public record RouteItemDto(
        String id,
        String topicId,
        String title,
        String technology,
        Integer position,
        RouteItemMode mode,
        RouteItemStatus status,
        RouteItemSource source
) {
}
