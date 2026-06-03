package com.example.learningplatform.service;

import com.example.learningplatform.entity.ProgressEvent;
import com.example.learningplatform.entity.ProgressEventType;
import com.example.learningplatform.repository.ProgressEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProgressEventService {

    private final ProgressEventRepository progressEventRepository;

    public void record(String userId, String routeId, String topicId, ProgressEventType type, Integer score, String details) {
        ProgressEvent event = new ProgressEvent();
        event.setUserId(userId);
        event.setRouteId(routeId);
        event.setTopicId(topicId);
        event.setType(type);
        event.setScore(score);
        event.setDetails(details);
        progressEventRepository.save(event);
    }
}
