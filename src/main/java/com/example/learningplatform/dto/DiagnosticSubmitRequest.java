package com.example.learningplatform.dto;

import com.example.learningplatform.entity.Direction;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record DiagnosticSubmitRequest(
        @NotNull(message = "Направление обязательно")
        Direction direction,

        @NotEmpty(message = "Нужно отправить хотя бы один ответ")
        Map<String, String> answers
) {
}
