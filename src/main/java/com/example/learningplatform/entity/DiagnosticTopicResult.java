package com.example.learningplatform.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.UUID;

@Entity
@Table(name = "diagnostic_topic_results")
@Data
public class DiagnosticTopicResult {

    @Id
    private String id;

    private String diagnosticResultId;

    private String userId;

    private String topicId;

    private Integer score;

    @Enumerated(EnumType.STRING)
    private TopicMasteryStatus status;

    @PrePersist
    void prePersist() {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
    }
}
