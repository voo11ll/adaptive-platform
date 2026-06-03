package com.example.learningplatform.controller;

import com.example.learningplatform.dto.DiagnosticQuestionDto;
import com.example.learningplatform.dto.DiagnosticResultDto;
import com.example.learningplatform.dto.DiagnosticSubmitRequest;
import com.example.learningplatform.entity.Direction;
import com.example.learningplatform.security.CurrentUserService;
import com.example.learningplatform.service.DiagnosticService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/diagnostics")
@RequiredArgsConstructor
public class DiagnosticController {

    private final DiagnosticService diagnosticService;
    private final CurrentUserService currentUserService;

    @GetMapping("/questions")
    public List<DiagnosticQuestionDto> questions(@RequestParam Direction direction) {
        return diagnosticService.publicQuestions(direction);
    }

    @PostMapping("/submit")
    public DiagnosticResultDto submit(@Valid @RequestBody DiagnosticSubmitRequest request) {
        return diagnosticService.submit(currentUserService.currentUserId(), request);
    }
}
