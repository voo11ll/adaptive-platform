package com.example.learningplatform.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "learning_route_items")
@Data
public class LearningRouteItem {

    @Id
    private String id;

    private String routeId;

    private String userId;

    private String topicId;

    private Integer position;

    @Enumerated(EnumType.STRING)
    private RouteItemMode mode;

    @Enumerated(EnumType.STRING)
    private RouteItemStatus status;

    @Enumerated(EnumType.STRING)
    private RouteItemSource source;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
