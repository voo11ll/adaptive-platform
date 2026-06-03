package com.example.learningplatform.controller;

import com.example.learningplatform.dto.GraphDto;
import com.example.learningplatform.entity.Direction;
import com.example.learningplatform.service.KnowledgeBaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/graph")
@RequiredArgsConstructor
public class GraphController {

    private final KnowledgeBaseService knowledgeBaseService;

    @GetMapping
    public GraphDto getGraph(
            @RequestParam Direction direction
    ) {
        return knowledgeBaseService.getGraph(direction);
    }
}
