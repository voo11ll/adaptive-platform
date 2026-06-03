package com.example.learningplatform.dto;

import java.util.List;

public record ReorderRouteRequest(
        List<String> topicIds
) {
}
