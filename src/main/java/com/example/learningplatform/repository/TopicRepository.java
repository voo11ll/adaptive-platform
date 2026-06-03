package com.example.learningplatform.repository;

import com.example.learningplatform.entity.Direction;
import com.example.learningplatform.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TopicRepository extends JpaRepository<Topic, String> {

    List<Topic> findByDirectionOrderBySequenceNumberAsc(Direction direction);

    List<Topic> findByDirection(Direction direction);
}
