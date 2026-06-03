package com.example.learningplatform.repository;

import com.example.learningplatform.entity.DiagnosticQuestion;
import com.example.learningplatform.entity.Direction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiagnosticQuestionRepository extends JpaRepository<DiagnosticQuestion, String> {
    List<DiagnosticQuestion> findByDirection(Direction direction);
}
