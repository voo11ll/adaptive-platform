package com.example.learningplatform.repository;

import com.example.learningplatform.entity.LearningRoute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LearningRouteRepository extends JpaRepository<LearningRoute, String> {
    Optional<LearningRoute> findByUserIdAndActiveTrue(String userId);

    List<LearningRoute> findByUserIdOrderByCreatedAtDesc(String userId);
}
