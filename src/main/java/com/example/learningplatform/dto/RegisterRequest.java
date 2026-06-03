package com.example.learningplatform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Email обязателен")
        @Email(message = "Email должен быть корректным")
        String email,

        @NotBlank(message = "Пароль обязателен")
        @Size(min = 8, max = 72, message = "Пароль должен содержать от 8 до 72 символов")
        String password,

        @NotBlank(message = "Имя обязательно")
        @Size(max = 120, message = "Имя не должно быть длиннее 120 символов")
        String fullName
) {
}
