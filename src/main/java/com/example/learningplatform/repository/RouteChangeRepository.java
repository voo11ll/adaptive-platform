package com.example.learningplatform.repository;

import com.example.learningplatform.entity.RouteChange;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RouteChangeRepository extends JpaRepository<RouteChange, String> {
    List<RouteChange> findByUserIdOrderByCreatedAtDesc(String userId);

    List<RouteChange> findByRouteIdOrderByCreatedAtDesc(String routeId);
}
