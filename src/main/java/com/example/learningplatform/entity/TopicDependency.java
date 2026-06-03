package com.example.learningplatform.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Table(name = "topic_dependencies")
@Data
public class TopicDependency {

    @Id
    private String id;

    private String topicId;

    private String dependsOnTopicId;

    @PrePersist
    void prePersist() {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
    }
}
