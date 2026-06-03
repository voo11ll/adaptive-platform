package com.example.learningplatform.repository;

import com.example.learningplatform.entity.DiagnosticResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiagnosticResultRepository extends JpaRepository<DiagnosticResult, String> {
    List<DiagnosticResult> findByUserIdOrderByCompletedAtDesc(String userId);
}
