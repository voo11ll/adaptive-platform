package com.example.learningplatform.service;

import com.example.learningplatform.dto.AnalyticsDto;
import com.example.learningplatform.dto.RouteDto;
import com.example.learningplatform.entity.AssessmentResult;
import com.example.learningplatform.repository.AssessmentResultRepository;
import com.example.learningplatform.repository.RouteChangeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final RouteService routeService;
    private final AssessmentResultRepository assessmentResultRepository;
    private final RouteChangeRepository routeChangeRepository;

    public AnalyticsDto summary(String userId) {
        RouteDto route = routeService.getActiveRoute(userId);
        int total = route.items().size();
        long completed = route.items().stream().filter(item -> item.status().name().equals("COMPLETED")).count();
        int completionPercent = total == 0 ? 100 : (int) Math.round((completed * 100.0) / total);

        List<AssessmentResult> assessments = assessmentResultRepository.findByUserIdOrderByCreatedAtAsc(userId);
        double average = assessments.stream().mapToInt(AssessmentResult::getScore).average().orElse(0);
        List<Integer> dynamics = assessments.stream().map(AssessmentResult::getScore).toList();
        List<String> history = routeChangeRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(change -> change.getCreatedAt() + " " + change.getType() + " " + change.getDescription())
                .toList();

        return new AnalyticsDto(userId, completionPercent, average, route.currentItem(), dynamics, history);
    }
}
