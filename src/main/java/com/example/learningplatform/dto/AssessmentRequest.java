package com.example.learningplatform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AssessmentRequest(
        @NotBlank(message = "topicId обязателен")
        String topicId,

        @NotNull(message = "Балл обязателен")
        @Min(value = 0, message = "Балл не может быть меньше 0")
        @Max(value = 100, message = "Балл не может быть больше 100")
        Integer score
) {
}
