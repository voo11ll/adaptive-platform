package com.example.learningplatform.dto;

import com.example.learningplatform.entity.Difficulty;
import com.example.learningplatform.entity.MaterialType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MaterialRequest(
        @NotBlank(message = "topicId обязателен")
        String topicId,

        @NotBlank(message = "Название материала обязательно")
        @Size(max = 255, message = "Название материала слишком длинное")
        String title,

        @NotNull(message = "Тип материала обязателен")
        MaterialType type,

        @NotNull(message = "Сложность обязательна")
        Difficulty difficulty,

        @NotBlank(message = "Содержание материала обязательно")
        @Size(max = 10000, message = "Материал не должен быть длиннее 10000 символов")
        String content,

        String url,

        boolean additional,

        Integer position
) {
}
