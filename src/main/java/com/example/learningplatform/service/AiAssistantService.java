package com.example.learningplatform.service;

import com.example.learningplatform.dto.AssistantRequest;
import com.example.learningplatform.dto.AssistantResponse;
import com.example.learningplatform.dto.RouteDto;
import com.example.learningplatform.entity.Material;
import com.example.learningplatform.entity.Topic;
import com.example.learningplatform.repository.MaterialRepository;
import com.example.learningplatform.repository.TopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AiAssistantService {

    private final TopicRepository topicRepository;
    private final MaterialRepository materialRepository;
    private final RouteService routeService;

    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    @Value("${ollama.model:llama3}")
    private String model;

    public AssistantResponse ask(String userId, AssistantRequest request) {
        String topicContext = Optional.ofNullable(request.topicId())
                .flatMap(topicRepository::findById)
                .map(this::topicContext)
                .orElse("No current topic context.");
        String routeContext;
        try {
            RouteDto route = routeService.getActiveRoute(userId);
            routeContext = route.items().stream()
                    .map(item -> item.position() + ". " + item.title() + " [" + item.status() + "]")
                    .collect(Collectors.joining("\n"));
        } catch (RuntimeException ex) {
            routeContext = "No active route.";
        }

        String prompt = """
                You are an educational assistant for an adaptive IT learning platform.
                You explain concepts, route decisions, and learning advice.
                You must not edit the route and must not generate new knowledge base content.

                Current topic:
                %s

                User route:
                %s

                User question:
                %s
                """.formatted(topicContext, routeContext, request.question());

        try {
            String answer = RestClient.create(ollamaBaseUrl)
                    .post()
                    .uri("/api/generate")
                    .body(Map.of("model", model, "prompt", prompt, "stream", false))
                    .retrieve()
                    .body(Map.class)
                    .get("response")
                    .toString();
            return new AssistantResponse(answer);
        } catch (RuntimeException ex) {
            return new AssistantResponse("AI assistant is unavailable. Check that Ollama is running and model '" + model + "' is installed.");
        }
    }

    private String topicContext(Topic topic) {
        String materials = materialRepository.findByTopicIdAndAdditionalOrderByPositionAsc(topic.getId(), false).stream()
                .map(Material::getTitle)
                .collect(Collectors.joining(", "));
        return topic.getTitle() + " (" + topic.getTechnology() + "). Materials: " + materials;
    }
}
