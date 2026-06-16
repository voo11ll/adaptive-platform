package com.example.learningplatform.dto;

import java.time.LocalDateTime;

public record MaterialNoteDto(
        String id,
        String materialId,
        String topicId,
        String note,
        boolean favorite,
        LocalDateTime updatedAt
) {
}
