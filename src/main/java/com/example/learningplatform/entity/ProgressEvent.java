package com.example.learningplatform.entity;

import jakarta.persistence.Column;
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
@Table(name = "progress_events")
@Data
public class ProgressEvent {

    @Id
    private String id;

    private String userId;

    private String routeId;

    private String topicId;

    @Enumerated(EnumType.STRING)
    private ProgressEventType type;

    private Integer score;

    @Column(length = 3000)
    private String details;

    private LocalDateTime createdAt;

    @PrePersist
    void prePersist() {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
        createdAt = LocalDateTime.now();
    }
}
