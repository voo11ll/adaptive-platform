package com.example.learningplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class GraphDto {

    private List<NodeDto> nodes;
    private List<EdgeDto> edges;

    // 🔥 добавили next step
    private String nextStepId;
}