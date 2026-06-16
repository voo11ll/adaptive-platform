package com.example.learningplatform.controller;

import com.example.learningplatform.dto.CareerGoalDto;
import com.example.learningplatform.entity.Direction;
import com.example.learningplatform.service.CareerGoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class CareerGoalController {

    private final CareerGoalService careerGoalService;

    @GetMapping
    public List<CareerGoalDto> goals(@RequestParam(required = false) Direction direction) {
        return careerGoalService.getGoals(direction);
    }
}
