package com.example.learningplatform.repository;

import com.example.learningplatform.entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaterialRepository extends JpaRepository<Material, String> {
    List<Material> findByTopicIdOrderByPositionAsc(String topicId);

    List<Material> findByTopicIdAndAdditionalOrderByPositionAsc(String topicId, boolean additional);
}
