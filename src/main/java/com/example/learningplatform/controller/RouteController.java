package com.example.learningplatform.controller;

import com.example.learningplatform.dto.AssessmentRequest;
import com.example.learningplatform.dto.AssessmentResponse;
import com.example.learningplatform.dto.ConstructorResponse;
import com.example.learningplatform.dto.ReorderRouteRequest;
import com.example.learningplatform.dto.RouteExplanationDto;
import com.example.learningplatform.dto.RouteDto;
import com.example.learningplatform.dto.RoutePreviewDto;
import com.example.learningplatform.dto.WeeklyPlanDto;
import com.example.learningplatform.entity.Direction;
import com.example.learningplatform.security.CurrentUserService;
import com.example.learningplatform.service.RouteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;
    private final CurrentUserService currentUserService;

    @PostMapping("/generate")
    public RouteDto generate(@RequestParam Direction direction) {
        return routeService.generateRoute(currentUserService.currentUserId(), direction);
    }

    @GetMapping("/active")
    public RouteDto active() {
        return routeService.getActiveRoute(currentUserService.currentUserId());
    }

    @GetMapping("/preview")
    public RoutePreviewDto preview(
            @RequestParam Direction direction,
            @RequestParam(defaultValue = "6") int weeklyHours
    ) {
        return routeService.previewRoute(currentUserService.currentUserId(), direction, weeklyHours);
    }

    @GetMapping("/explanation")
    public RouteExplanationDto explanation() {
        return routeService.explainActiveRoute(currentUserService.currentUserId());
    }

    @GetMapping("/weekly-plan")
    public WeeklyPlanDto weeklyPlan(@RequestParam(defaultValue = "6") int weeklyHours) {
        return routeService.weeklyPlan(currentUserService.currentUserId(), weeklyHours);
    }

    @PostMapping("/{routeId}/topics/{topicId}")
    public ConstructorResponse addTopic(
            @PathVariable String routeId,
            @PathVariable String topicId
    ) {
        return routeService.addTopic(routeId, currentUserService.currentUserId(), topicId);
    }

    @DeleteMapping("/{routeId}/topics/{topicId}")
    public ConstructorResponse removeTopic(
            @PathVariable String routeId,
            @PathVariable String topicId
    ) {
        return routeService.removeTopic(routeId, currentUserService.currentUserId(), topicId);
    }

    @PostMapping("/topics/{topicId}/start")
    public RouteDto startTopic(@PathVariable String topicId) {
        return routeService.startTopic(currentUserService.currentUserId(), topicId);
    }

    @PutMapping("/{routeId}/reorder")
    public ConstructorResponse reorder(@PathVariable String routeId, @RequestBody ReorderRouteRequest request) {
        return routeService.reorder(routeId, currentUserService.currentUserId(), request.topicIds());
    }

    @PostMapping("/assessment")
    public AssessmentResponse assessment(@Valid @RequestBody AssessmentRequest request) {
        return routeService.submitAssessment(currentUserService.currentUserId(), request.topicId(), request.score());
    }
}
