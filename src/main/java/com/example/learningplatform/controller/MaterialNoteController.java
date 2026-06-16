package com.example.learningplatform.controller;

import com.example.learningplatform.dto.MaterialNoteDto;
import com.example.learningplatform.dto.MaterialNoteRequest;
import com.example.learningplatform.security.CurrentUserService;
import com.example.learningplatform.service.MaterialNoteService;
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
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class MaterialNoteController {

    private final MaterialNoteService materialNoteService;
    private final CurrentUserService currentUserService;

    @GetMapping
    public List<MaterialNoteDto> byTopic(@RequestParam String topicId) {
        return materialNoteService.getByTopic(currentUserService.currentUserId(), topicId);
    }

    @GetMapping("/favorites")
    public List<MaterialNoteDto> favorites() {
        return materialNoteService.favorites(currentUserService.currentUserId());
    }

    @PostMapping
    public MaterialNoteDto save(@Valid @RequestBody MaterialNoteRequest request) {
        return materialNoteService.save(currentUserService.currentUserId(), request);
    }
}
