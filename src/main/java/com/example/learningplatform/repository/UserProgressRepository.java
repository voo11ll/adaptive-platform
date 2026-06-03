package com.example.learningplatform.repository;

import com.example.learningplatform.entity.UserProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserProgressRepository extends JpaRepository<UserProgress, String> {

    List<UserProgress> findByUserId(String userId);

    Optional<UserProgress> findByUserIdAndTopicId(String userId, String topicId);
}
