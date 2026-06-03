package com.example.learningplatform.repository;

import com.example.learningplatform.entity.DiagnosticTopicResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiagnosticTopicResultRepository extends JpaRepository<DiagnosticTopicResult, String> {
    List<DiagnosticTopicResult> findByDiagnosticResultId(String diagnosticResultId);
}
