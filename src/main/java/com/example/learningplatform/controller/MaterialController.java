package com.example.learningplatform.controller;

import com.example.learningplatform.entity.Material;
import com.example.learningplatform.service.KnowledgeBaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final KnowledgeBaseService knowledgeBaseService;

    @GetMapping
    public List<Material> getByTopic(
            @RequestParam String topicId,
            @RequestParam(defaultValue = "false") boolean includeAdditional
    ) {
        return knowledgeBaseService.getMaterials(topicId, includeAdditional);
    }
}
