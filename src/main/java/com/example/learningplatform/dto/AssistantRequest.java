package com.example.learningplatform.dto;

import jakarta.validation.constraints.Size;

public record AssistantRequest(
        String topicId,

        @Size(min = 3, max = 3000, message = "Вопрос должен содержать от 3 до 3000 символов")
        String question
) {
}
