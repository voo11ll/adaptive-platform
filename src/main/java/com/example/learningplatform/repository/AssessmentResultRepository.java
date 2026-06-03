package com.example.learningplatform.repository;

import com.example.learningplatform.entity.AssessmentResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentResultRepository extends JpaRepository<AssessmentResult, String> {
    List<AssessmentResult> findByUserIdOrderByCreatedAtAsc(String userId);
}
