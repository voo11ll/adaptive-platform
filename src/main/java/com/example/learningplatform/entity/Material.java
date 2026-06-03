package com.example.learningplatform.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Table(name = "materials")
@Data
public class Material {

    @Id
    private String id;

    private String topicId;

    private String title;

    @Enumerated(EnumType.STRING)
    private MaterialType type;

    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    @Column(length = 10000)
    private String content;

    private String url;

    private boolean additional;

    private Integer position;

    @PrePersist
    void prePersist() {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
    }
}
