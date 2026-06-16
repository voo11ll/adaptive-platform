package com.example.learningplatform.controller;

import com.example.learningplatform.dto.MaterialRequest;
import com.example.learningplatform.entity.Direction;
import com.example.learningplatform.entity.Material;
import com.example.learningplatform.entity.Topic;
import com.example.learningplatform.service.KnowledgeBaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
@RequiredArgsConstructor
public class KnowledgeBaseController {

    private final KnowledgeBaseService knowledgeBaseService;

    @GetMapping("/topics")
    public List<Topic> topics(@RequestParam Direction direction) {
        return knowledgeBaseService.getTopics(direction);
    }

    @PostMapping("/admin/materials")
    @PreAuthorize("hasRole('ADMIN')")
    public Material createMaterial(@Valid @RequestBody MaterialRequest request) {
        return knowledgeBaseService.createMaterial(request);
    }

    @PutMapping("/admin/materials/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Material updateMaterial(@PathVariable String id, @Valid @RequestBody MaterialRequest request) {
        return knowledgeBaseService.updateMaterial(id, request);
    }

    @DeleteMapping("/admin/materials/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteMaterial(@PathVariable String id) {
        knowledgeBaseService.deleteMaterial(id);
    }
}
