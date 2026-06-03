package com.example.learningplatform.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "diagnostic_results")
@Data
public class DiagnosticResult {

    @Id
    private String id;

    private String userId;

    @Enumerated(EnumType.STRING)
    private Direction direction;

    private Integer totalScore;

    private LocalDateTime completedAt;

    @PrePersist
    void prePersist() {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
        completedAt = LocalDateTime.now();
    }
}
