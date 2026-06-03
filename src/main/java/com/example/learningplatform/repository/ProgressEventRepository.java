package com.example.learningplatform.repository;

import com.example.learningplatform.entity.ProgressEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgressEventRepository extends JpaRepository<ProgressEvent, String> {
    List<ProgressEvent> findByUserIdOrderByCreatedAtDesc(String userId);
}
