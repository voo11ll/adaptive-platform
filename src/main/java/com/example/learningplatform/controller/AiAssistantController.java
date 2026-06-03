package com.example.learningplatform.controller;

import com.example.learningplatform.dto.AssistantRequest;
import com.example.learningplatform.dto.AssistantResponse;
import com.example.learningplatform.security.CurrentUserService;
import com.example.learningplatform.service.AiAssistantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assistant")
@RequiredArgsConstructor
public class AiAssistantController {

    private final AiAssistantService aiAssistantService;
    private final CurrentUserService currentUserService;

    @PostMapping("/ask")
    public AssistantResponse ask(@Valid @RequestBody AssistantRequest request) {
        return aiAssistantService.ask(currentUserService.currentUserId(), request);
    }
}
