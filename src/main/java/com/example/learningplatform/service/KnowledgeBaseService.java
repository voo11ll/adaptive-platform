package com.example.learningplatform.service;

import com.example.learningplatform.dto.EdgeDto;
import com.example.learningplatform.dto.GraphDto;
import com.example.learningplatform.dto.NodeDto;
import com.example.learningplatform.entity.Direction;
import com.example.learningplatform.entity.Material;
import com.example.learningplatform.entity.Topic;
import com.example.learningplatform.repository.MaterialRepository;
import com.example.learningplatform.repository.TopicDependencyRepository;
import com.example.learningplatform.repository.TopicRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class KnowledgeBaseService {

    private final TopicRepository topicRepository;
    private final TopicDependencyRepository topicDependencyRepository;
    private final MaterialRepository materialRepository;

    public List<Topic> getTopics(Direction direction) {
        return topicRepository.findByDirectionOrderBySequenceNumberAsc(direction);
    }

    public List<Material> getMaterials(String topicId, boolean includeAdditional) {
        if (includeAdditional) {
            return materialRepository.findByTopicIdOrderByPositionAsc(topicId);
        }
        return materialRepository.findByTopicIdAndAdditionalOrderByPositionAsc(topicId, false);
    }

    public GraphDto getGraph(Direction direction) {
        List<Topic> topics = getTopics(direction);
        Set<String> topicIds = topics.stream().map(Topic::getId).collect(Collectors.toSet());
        List<NodeDto> nodes = topics.stream()
                .map(topic -> new NodeDto(topic.getId(), topic.getTitle(), topic.getTechnology()))
                .toList();
        List<EdgeDto> edges = topicDependencyRepository.findAll().stream()
                .filter(dep -> topicIds.contains(dep.getTopicId()) && topicIds.contains(dep.getDependsOnTopicId()))
                .map(dep -> new EdgeDto(dep.getDependsOnTopicId(), dep.getTopicId()))
                .toList();
        return new GraphDto(nodes, edges, null);
    }
}
