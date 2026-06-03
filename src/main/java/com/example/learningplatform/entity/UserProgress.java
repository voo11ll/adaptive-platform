package com.example.learningplatform.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "user_progress")
@Data
public class UserProgress {

    @Id
    private String id;

    private String userId;

    private String topicId;

    @Enumerated(EnumType.STRING)
    private TopicMasteryStatus status;

    private Integer lastScore;

    private Integer attempts;

    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
        if (attempts == null) {
            attempts = 0;
        }
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
