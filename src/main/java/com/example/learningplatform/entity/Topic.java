package com.example.learningplatform.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Table(name = "topics")
@Data
public class Topic {

    @Id
    private String id;

    private String title;

    @Enumerated(EnumType.STRING)
    private Direction direction;

    private String technology;

    private Integer sequenceNumber;

    @Column(length = 2000)
    private String description;

    private boolean targetTopic;

    @PrePersist
    void prePersist() {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
    }
}
