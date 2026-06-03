package com.example.learningplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EdgeDto {
    private String source;
    private String target;
}