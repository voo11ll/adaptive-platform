package com.example.learningplatform.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "user_profiles")
@Data
public class UserProfile {

    @Id
    private String id;

    @Column(unique = true, nullable = false)
    private String userId;

    private String careerGoalId;

    @Enumerated(EnumType.STRING)
    private Direction direction;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_profile_technologies", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "technology")
    private Set<String> desiredTechnologies = new LinkedHashSet<>();

    @Enumerated(EnumType.STRING)
    private SkillLevel currentLevel;

    @Column(length = 3000)
    private String professionalGoals;

    @Enumerated(EnumType.STRING)
    private LearningPreference preferredFormat;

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
