package com.example.learningplatform.repository;

import com.example.learningplatform.entity.TopicDependency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TopicDependencyRepository extends JpaRepository<TopicDependency, String> {
    List<TopicDependency> findByTopicId(String topicId);

    List<TopicDependency> findByDependsOnTopicId(String dependsOnTopicId);
}
