package com.example.learningplatform.dto;

import com.example.learningplatform.entity.Direction;
import com.example.learningplatform.entity.LearningPreference;
import com.example.learningplatform.entity.SkillLevel;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record ProfileRequest(
        String careerGoalId,

        @NotNull(message = "Направление обязательно")
        Direction direction,

        @NotEmpty(message = "Укажите хотя бы одну технологию")
        @Size(max = 12, message = "Можно указать не больше 12 технологий")
        Set<String> desiredTechnologies,

        @NotNull(message = "Текущий уровень обязателен")
        SkillLevel currentLevel,

        @NotNull(message = "Профессиональная цель обязательна")
        @Size(min = 10, max = 3000, message = "Цель должна содержать от 10 до 3000 символов")
        String professionalGoals,

        @NotNull(message = "Предпочтительный формат обязателен")
        LearningPreference preferredFormat
) {
}
