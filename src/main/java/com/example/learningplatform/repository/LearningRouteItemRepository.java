package com.example.learningplatform.repository;

import com.example.learningplatform.entity.LearningRouteItem;
import com.example.learningplatform.entity.RouteItemStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LearningRouteItemRepository extends JpaRepository<LearningRouteItem, String> {
    List<LearningRouteItem> findByRouteIdOrderByPositionAsc(String routeId);

    Optional<LearningRouteItem> findByRouteIdAndTopicId(String routeId, String topicId);

    Optional<LearningRouteItem> findFirstByRouteIdAndStatusInOrderByPositionAsc(String routeId, List<RouteItemStatus> statuses);

    boolean existsByRouteIdAndTopicId(String routeId, String topicId);
}
