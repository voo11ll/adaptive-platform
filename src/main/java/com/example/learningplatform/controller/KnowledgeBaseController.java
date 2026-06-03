package com.example.learningplatform.controller;

import com.example.learningplatform.entity.Direction;
import com.example.learningplatform.entity.Topic;
import com.example.learningplatform.service.KnowledgeBaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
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
}
