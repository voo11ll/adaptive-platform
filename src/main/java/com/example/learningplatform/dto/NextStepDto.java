package com.example.learningplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NextStepDto {
    private String topicId;
    private String label;
}