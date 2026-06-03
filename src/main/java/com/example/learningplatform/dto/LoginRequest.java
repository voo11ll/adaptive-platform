package com.example.learningplatform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Email обязателен")
        @Email(message = "Email должен быть корректным")
        String email,

        @NotBlank(message = "Пароль обязателен")
        String password
) {
}
