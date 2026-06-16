package com.example.learningplatform.repository;

import com.example.learningplatform.entity.CareerGoal;
import com.example.learningplatform.entity.Direction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CareerGoalRepository extends JpaRepository<CareerGoal, String> {
    List<CareerGoal> findByActiveTrueOrderByDirectionAscTitleAsc();

    List<CareerGoal> findByDirectionAndActiveTrueOrderByTitleAsc(Direction direction);
}
