package com.example.learningplatform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MaterialNoteRequest(
        @NotBlank(message = "materialId обязателен")
        String materialId,

        @NotBlank(message = "topicId обязателен")
        String topicId,

        @Size(max = 5000, message = "Заметка не должна быть длиннее 5000 символов")
        String note,

        boolean favorite
) {
}
