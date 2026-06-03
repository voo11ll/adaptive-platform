package com.example.learningplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class NodeDto {
    private String id;
    private String label;
    private String status;
}