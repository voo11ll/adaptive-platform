package com.example.learningplatform.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.UUID;

@Entity
@Table(name = "diagnostic_questions")
@Data
public class DiagnosticQuestion {

    @Id
    private String id;

    @Enumerated(EnumType.STRING)
    private Direction direction;

    private String topicId;

    @Column(length = 3000)
    private String questionText;

    @Column(length = 3000)
    private String optionsText;

    private String correctAnswer;

    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    @PrePersist
    void prePersist() {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
    }
}
