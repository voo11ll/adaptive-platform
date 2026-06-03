package com.example.learningplatform.dto;

import com.example.learningplatform.entity.Direction;

import java.util.List;

public record RouteDto(
        String id,
        String userId,
        Direction direction,
        RouteItemDto currentItem,
        List<RouteItemDto> items
) {
}
