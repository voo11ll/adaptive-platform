package com.example.learningplatform.service;

import com.example.learningplatform.dto.CareerGoalDto;
import com.example.learningplatform.entity.CareerGoal;
import com.example.learningplatform.entity.Direction;
import com.example.learningplatform.repository.CareerGoalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CareerGoalService {

    private final CareerGoalRepository careerGoalRepository;

    public List<CareerGoalDto> getGoals(Direction direction) {
        List<CareerGoal> goals = direction == null
                ? careerGoalRepository.findByActiveTrueOrderByDirectionAscTitleAsc()
                : careerGoalRepository.findByDirectionAndActiveTrueOrderByTitleAsc(direction);
        return goals.stream().map(this::toDto).toList();
    }

    private CareerGoalDto toDto(CareerGoal goal) {
        return new CareerGoalDto(
                goal.getId(),
                goal.getTitle(),
                goal.getDirection(),
                goal.getDescription(),
                goal.getTechnologies(),
                goal.getRecommendedLevel(),
                goal.getWeeklyHoursHint()
        );
    }
}
