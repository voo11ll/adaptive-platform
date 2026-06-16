package com.example.learningplatform.service;

import com.example.learningplatform.dto.AnalyticsDto;
import com.example.learningplatform.dto.RouteDto;
import com.example.learningplatform.entity.RouteItemStatus;
import com.example.learningplatform.entity.AssessmentResult;
import com.example.learningplatform.repository.AssessmentResultRepository;
import com.example.learningplatform.repository.RouteChangeRepository;
import com.example.learningplatform.repository.TopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final RouteService routeService;
    private final AssessmentResultRepository assessmentResultRepository;
    private final RouteChangeRepository routeChangeRepository;
    private final TopicRepository topicRepository;

    public AnalyticsDto summary(String userId) {
        RouteDto route = routeService.getActiveRoute(userId);
        int total = route.items().size();
        long completed = route.items().stream().filter(item -> item.status() == RouteItemStatus.COMPLETED).count();
        long remaining = total - completed;
        int completionPercent = total == 0 ? 100 : (int) Math.round((completed * 100.0) / total);

        List<AssessmentResult> assessments = assessmentResultRepository.findByUserIdOrderByCreatedAtAsc(userId);
        double average = assessments.stream().mapToInt(AssessmentResult::getScore).average().orElse(0);
        List<Integer> dynamics = assessments.stream().map(AssessmentResult::getScore).toList();
        Map<String, String> topicTitles = topicRepository.findAllById(assessments.stream().map(AssessmentResult::getTopicId).toList())
                .stream()
                .collect(Collectors.toMap(topic -> topic.getId(), topic -> topic.getTitle()));
        Map<String, Integer> lastScoreByTopic = new LinkedHashMap<>();
        assessments.forEach(assessment -> lastScoreByTopic.put(assessment.getTopicId(), assessment.getScore()));
        List<String> strongTopics = lastScoreByTopic.entrySet().stream()
                .filter(entry -> entry.getValue() >= 80)
                .map(entry -> topicTitles.getOrDefault(entry.getKey(), entry.getKey()) + " · " + entry.getValue() + "%")
                .toList();
        List<String> weakTopics = lastScoreByTopic.entrySet().stream()
                .filter(entry -> entry.getValue() < 80)
                .map(entry -> topicTitles.getOrDefault(entry.getKey(), entry.getKey()) + " · " + entry.getValue() + "%")
                .toList();
        List<String> nextActions = route.currentItem() == null
                ? List.of("Маршрут завершён. Добавьте новую цель или повторите материалы из избранного.")
                : List.of(
                "Открыть материалы блока: " + route.currentItem().title(),
                "Сохранить полезные ссылки в избранное",
                "После практики отправить проверочную работу"
        );
        List<String> history = routeChangeRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(change -> change.getCreatedAt() + " " + change.getType() + " " + change.getDescription())
                .toList();

        int estimatedWeeksLeft = (int) Math.ceil(remaining / 2.0);
        return new AnalyticsDto(
                userId,
                completionPercent,
                average,
                route.currentItem(),
                completed,
                total,
                remaining,
                estimatedWeeksLeft,
                strongTopics,
                weakTopics,
                nextActions,
                dynamics,
                history
        );
    }
}
