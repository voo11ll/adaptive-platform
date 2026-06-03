package com.example.learningplatform.service;

import com.example.learningplatform.dto.AssessmentResponse;
import com.example.learningplatform.dto.ConstructorResponse;
import com.example.learningplatform.dto.RouteDto;
import com.example.learningplatform.dto.RouteItemDto;
import com.example.learningplatform.entity.AssessmentResult;
import com.example.learningplatform.entity.Direction;
import com.example.learningplatform.entity.LearningRoute;
import com.example.learningplatform.entity.LearningRouteItem;
import com.example.learningplatform.entity.Material;
import com.example.learningplatform.entity.ProgressEventType;
import com.example.learningplatform.entity.RouteChange;
import com.example.learningplatform.entity.RouteChangeType;
import com.example.learningplatform.entity.RouteItemMode;
import com.example.learningplatform.entity.RouteItemSource;
import com.example.learningplatform.entity.RouteItemStatus;
import com.example.learningplatform.entity.SkillLevel;
import com.example.learningplatform.entity.Topic;
import com.example.learningplatform.entity.TopicDependency;
import com.example.learningplatform.entity.TopicMasteryStatus;
import com.example.learningplatform.entity.UserProfile;
import com.example.learningplatform.entity.UserProgress;
import com.example.learningplatform.repository.AssessmentResultRepository;
import com.example.learningplatform.repository.LearningRouteItemRepository;
import com.example.learningplatform.repository.LearningRouteRepository;
import com.example.learningplatform.repository.MaterialRepository;
import com.example.learningplatform.repository.RouteChangeRepository;
import com.example.learningplatform.repository.TopicDependencyRepository;
import com.example.learningplatform.repository.TopicRepository;
import com.example.learningplatform.repository.UserProfileRepository;
import com.example.learningplatform.repository.UserProgressRepository;
import lombok.RequiredArgsConstructor;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.DirectedAcyclicGraph;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final TopicRepository topicRepository;
    private final TopicDependencyRepository dependencyRepository;
    private final UserProgressRepository progressRepository;
    private final UserProfileRepository profileRepository;
    private final LearningRouteRepository routeRepository;
    private final LearningRouteItemRepository routeItemRepository;
    private final RouteChangeRepository routeChangeRepository;
    private final AssessmentResultRepository assessmentResultRepository;
    private final MaterialRepository materialRepository;
    private final ProgressEventService progressEventService;

    @Transactional
    public RouteDto generateRoute(String userId, Direction direction) {
        routeRepository.findByUserIdAndActiveTrue(userId).ifPresent(active -> {
            active.setActive(false);
            routeRepository.save(active);
        });

        LearningRoute route = new LearningRoute();
        route.setUserId(userId);
        route.setDirection(direction);
        route.setActive(true);
        route = routeRepository.save(route);

        List<Topic> topics = topicRepository.findByDirectionOrderBySequenceNumberAsc(direction);
        List<TopicDependency> dependencies = dependencyRepository.findAll();
        UserProfile profile = profileRepository.findByUserId(userId).orElse(null);
        Set<String> desiredTechnologies = desiredTechnologies(profile);
        Map<String, UserProgress> progressByTopic = progressRepository.findByUserId(userId).stream()
                .collect(Collectors.toMap(UserProgress::getTopicId, progress -> progress));
        Set<String> directTargetTopicIds = resolveDirectTargetTopicIds(profile, desiredTechnologies, topics);
        Set<String> requiredTopicIds = resolveRequiredTopicIds(
                profile,
                desiredTechnologies,
                directTargetTopicIds,
                topics,
                dependencies,
                progressByTopic
        );

        List<String> orderedTopicIds = topologicalTopicIds(topics, dependencies, desiredTechnologies).stream()
                .filter(requiredTopicIds::contains)
                .filter(topicId -> !isMastered(progressByTopic.get(topicId)))
                .toList();

        int position = 1;
        for (String topicId : orderedTopicIds) {
            LearningRouteItem item = new LearningRouteItem();
            item.setRouteId(route.getId());
            item.setUserId(userId);
            item.setTopicId(topicId);
            item.setPosition(position);
            item.setMode(modeFor(profile, progressByTopic.get(topicId), topicId, directTargetTopicIds));
            item.setSource(RouteItemSource.GENERATED);
            item.setStatus(position == 1 ? RouteItemStatus.AVAILABLE : RouteItemStatus.LOCKED);
            routeItemRepository.save(item);
            position++;
        }

        saveChange(route.getId(), userId, null, RouteChangeType.GENERATED, "Route generated after profile or diagnostic data");
        progressEventService.record(userId, route.getId(), null, ProgressEventType.ROUTE_GENERATED, null, "Route generated");
        return getRoute(route.getId(), userId);
    }

    public RouteDto getActiveRoute(String userId) {
        LearningRoute route = routeRepository.findByUserIdAndActiveTrue(userId)
                .orElseThrow(() -> new IllegalArgumentException("Active route not found for userId=" + userId));
        return getRoute(route.getId(), userId);
    }

    public RouteDto getRoute(String routeId, String userId) {
        LearningRoute route = routeRepository.findById(routeId)
                .orElseThrow(() -> new IllegalArgumentException("Route not found: " + routeId));
        if (!route.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Route does not belong to userId=" + userId);
        }
        List<LearningRouteItem> items = routeItemRepository.findByRouteIdOrderByPositionAsc(routeId);
        Map<String, Topic> topics = topicRepository.findAllById(items.stream().map(LearningRouteItem::getTopicId).toList())
                .stream()
                .collect(Collectors.toMap(Topic::getId, topic -> topic));
        List<RouteItemDto> itemDtos = items.stream()
                .map(item -> toDto(item, topics.get(item.getTopicId())))
                .toList();
        RouteItemDto currentItem = itemDtos.stream()
                .filter(item -> item.status() == RouteItemStatus.IN_PROGRESS || item.status() == RouteItemStatus.AVAILABLE || item.status() == RouteItemStatus.NEEDS_REVIEW)
                .findFirst()
                .orElse(null);
        return new RouteDto(route.getId(), route.getUserId(), route.getDirection(), currentItem, itemDtos);
    }

    @Transactional
    public RouteDto startTopic(String userId, String topicId) {
        LearningRoute route = routeRepository.findByUserIdAndActiveTrue(userId)
                .orElseThrow(() -> new IllegalArgumentException("Active route not found for userId=" + userId));
        LearningRouteItem item = routeItemRepository.findByRouteIdAndTopicId(route.getId(), topicId)
                .orElseThrow(() -> new IllegalArgumentException("Topic is not in active route: " + topicId));

        if (item.getStatus() == RouteItemStatus.LOCKED) {
            throw new IllegalArgumentException("Блок пока закрыт. Сначала завершите предыдущие темы.");
        }
        if (item.getStatus() == RouteItemStatus.AVAILABLE) {
            item.setStatus(RouteItemStatus.IN_PROGRESS);
            routeItemRepository.save(item);
            progressEventService.record(userId, route.getId(), topicId, ProgressEventType.TOPIC_STARTED, null, "Topic started");
        }
        return getRoute(route.getId(), userId);
    }

    @Transactional
    public AssessmentResponse submitAssessment(String userId, String topicId, int score) {
        LearningRoute route = routeRepository.findByUserIdAndActiveTrue(userId)
                .orElseThrow(() -> new IllegalArgumentException("Active route not found for userId=" + userId));
        LearningRouteItem item = routeItemRepository.findByRouteIdAndTopicId(route.getId(), topicId)
                .orElseThrow(() -> new IllegalArgumentException("Topic is not in active route: " + topicId));
        if (item.getStatus() == RouteItemStatus.LOCKED) {
            throw new IllegalArgumentException("Нельзя сдавать закрытый блок. Сначала завершите предыдущие темы.");
        }
        if (item.getStatus() == RouteItemStatus.COMPLETED) {
            throw new IllegalArgumentException("Блок уже завершён. Повторный просмотр материалов не меняет статус.");
        }

        String action;
        List<String> addedTopicIds = new ArrayList<>();
        List<String> recommendedMaterialIds = new ArrayList<>();

        AssessmentResult result = new AssessmentResult();
        result.setUserId(userId);
        result.setRouteId(route.getId());
        result.setTopicId(topicId);
        result.setScore(score);

        if (score >= 80) {
            action = "MASTERED_GO_NEXT";
            item.setStatus(RouteItemStatus.COMPLETED);
            routeItemRepository.save(item);
            updateProgress(userId, topicId, TopicMasteryStatus.MASTERED, score);
            unlockNext(route.getId());
            progressEventService.record(userId, route.getId(), topicId, ProgressEventType.TOPIC_COMPLETED, score, action);
        } else if (score >= 50) {
            action = "ADD_PRACTICE_AND_RETRY";
            item.setStatus(RouteItemStatus.NEEDS_REVIEW);
            updateProgress(userId, topicId, TopicMasteryStatus.PARTIALLY_MASTERED, score);
            recommendedMaterialIds = additionalMaterials(topicId).stream()
                    .filter(material -> material.getType().name().equals("PRACTICE"))
                    .map(Material::getId)
                    .toList();
            saveChange(route.getId(), userId, topicId, RouteChangeType.ADAPTED, "Additional practice recommended");
        } else {
            action = "ADD_THEORY_PRACTICE_AND_CHECK_PREREQUISITES";
            item.setStatus(RouteItemStatus.NEEDS_REVIEW);
            updateProgress(userId, topicId, TopicMasteryStatus.NOT_MASTERED, score);
            recommendedMaterialIds = additionalMaterials(topicId).stream().map(Material::getId).toList();
            addedTopicIds = addWeakPrerequisites(route, userId, topicId);
            saveChange(route.getId(), userId, topicId, RouteChangeType.ADAPTED, "Additional support and prerequisite check");
        }

        routeItemRepository.save(item);
        result.setAction(action);
        assessmentResultRepository.save(result);
        progressEventService.record(userId, route.getId(), topicId, ProgressEventType.ASSESSMENT_SUBMITTED, score, action);
        return new AssessmentResponse(topicId, score, action, getRoute(route.getId(), userId), addedTopicIds, recommendedMaterialIds);
    }

    @Transactional
    public ConstructorResponse addTopic(String routeId, String userId, String topicId) {
        LearningRoute route = routeRepository.findById(routeId)
                .orElseThrow(() -> new IllegalArgumentException("Route not found: " + routeId));
        ensureUser(route, userId);
        if (routeItemRepository.existsByRouteIdAndTopicId(routeId, topicId)) {
            return new ConstructorResponse(false, List.of("Topic already exists in route"), getRoute(routeId, userId));
        }

        List<LearningRouteItem> currentItems = routeItemRepository.findByRouteIdOrderByPositionAsc(routeId);
        Set<String> currentTopicIds = currentItems.stream().map(LearningRouteItem::getTopicId).collect(Collectors.toSet());
        List<String> warnings = dependencyRepository.findByTopicId(topicId).stream()
                .map(TopicDependency::getDependsOnTopicId)
                .filter(dependsOn -> !currentTopicIds.contains(dependsOn))
                .map(dependsOn -> "Missing prerequisite topic: " + dependsOn)
                .toList();

        LearningRouteItem item = new LearningRouteItem();
        item.setRouteId(routeId);
        item.setUserId(userId);
        item.setTopicId(topicId);
        item.setPosition(currentItems.size() + 1);
        item.setMode(RouteItemMode.FULL);
        item.setSource(RouteItemSource.MANUAL);
        item.setStatus(currentItems.isEmpty() ? RouteItemStatus.AVAILABLE : RouteItemStatus.LOCKED);
        routeItemRepository.save(item);
        saveChange(routeId, userId, topicId, RouteChangeType.TOPIC_ADDED, "Topic added manually");
        return new ConstructorResponse(warnings.isEmpty(), warnings, getRoute(routeId, userId));
    }

    @Transactional
    public ConstructorResponse removeTopic(String routeId, String userId, String topicId) {
        LearningRoute route = routeRepository.findById(routeId)
                .orElseThrow(() -> new IllegalArgumentException("Route not found: " + routeId));
        ensureUser(route, userId);
        List<LearningRouteItem> items = routeItemRepository.findByRouteIdOrderByPositionAsc(routeId);
        Set<String> routeTopicIds = items.stream().map(LearningRouteItem::getTopicId).collect(Collectors.toSet());
        List<String> dependents = dependencyRepository.findByDependsOnTopicId(topicId).stream()
                .map(TopicDependency::getTopicId)
                .filter(routeTopicIds::contains)
                .toList();
        if (!dependents.isEmpty()) {
            return new ConstructorResponse(false, List.of("Cannot remove topic. Dependent topics in route: " + dependents), getRoute(routeId, userId));
        }
        LearningRouteItem item = routeItemRepository.findByRouteIdAndTopicId(routeId, topicId)
                .orElseThrow(() -> new IllegalArgumentException("Topic is not in route: " + topicId));
        routeItemRepository.delete(item);
        normalizePositions(routeId);
        saveChange(routeId, userId, topicId, RouteChangeType.TOPIC_REMOVED, "Topic removed manually");
        return new ConstructorResponse(true, List.of(), getRoute(routeId, userId));
    }

    @Transactional
    public ConstructorResponse reorder(String routeId, String userId, List<String> topicIds) {
        LearningRoute route = routeRepository.findById(routeId)
                .orElseThrow(() -> new IllegalArgumentException("Route not found: " + routeId));
        ensureUser(route, userId);
        List<LearningRouteItem> items = routeItemRepository.findByRouteIdOrderByPositionAsc(routeId);
        Set<String> existingIds = items.stream().map(LearningRouteItem::getTopicId).collect(Collectors.toSet());
        if (!existingIds.equals(new HashSet<>(topicIds))) {
            return new ConstructorResponse(false, List.of("Reorder list must contain exactly current route topics"), getRoute(routeId, userId));
        }
        List<String> warnings = validateDependencyOrder(topicIds);
        if (!warnings.isEmpty()) {
            return new ConstructorResponse(false, warnings, getRoute(routeId, userId));
        }
        Map<String, LearningRouteItem> byTopic = items.stream().collect(Collectors.toMap(LearningRouteItem::getTopicId, item -> item));
        for (int i = 0; i < topicIds.size(); i++) {
            LearningRouteItem item = byTopic.get(topicIds.get(i));
            item.setPosition(i + 1);
            routeItemRepository.save(item);
        }
        saveChange(routeId, userId, null, RouteChangeType.REORDERED, "Route reordered manually");
        return new ConstructorResponse(true, List.of(), getRoute(routeId, userId));
    }

    private Set<String> desiredTechnologies(UserProfile profile) {
        return profile == null ? Set.of() : profile.getDesiredTechnologies();
    }

    private Set<String> resolveDirectTargetTopicIds(UserProfile profile, Set<String> desiredTechnologies, List<Topic> topics) {
        Set<String> required = new LinkedHashSet<>();
        if (desiredTechnologies == null || desiredTechnologies.isEmpty()) {
            topics.stream()
                    .filter(Topic::isTargetTopic)
                    .map(Topic::getId)
                    .forEach(required::add);
        } else {
            topics.stream()
                    .filter(topic -> desiredTechnologies.stream().anyMatch(technology -> matchesDirectInterest(topic, technology)))
                    .map(Topic::getId)
                    .forEach(required::add);
        }
        addGoalBasedTargets(profile, topics, required);
        applyLevelDirectTargetFilter(profile, topics, required, desiredTechnologies);
        if (required.isEmpty()) {
            topics.stream()
                    .filter(Topic::isTargetTopic)
                    .map(Topic::getId)
                    .forEach(required::add);
        }
        return required;
    }

    private void applyLevelDirectTargetFilter(UserProfile profile, List<Topic> topics, Set<String> required, Set<String> desiredTechnologies) {
        SkillLevel level = profile == null ? SkillLevel.BEGINNER : profile.getCurrentLevel();
        if (level == SkillLevel.BEGINNER || level == SkillLevel.BASIC) {
            return;
        }

        Map<String, Topic> topicById = topics.stream().collect(Collectors.toMap(Topic::getId, topic -> topic));
        required.removeIf(topicId -> {
            Topic topic = topicById.get(topicId);
            if (topic == null || topic.isTargetTopic()) {
                return false;
            }
            if (level == SkillLevel.INTERMEDIATE) {
                return isIntroductoryTopic(topic) && isRequestedOnlyAsBroadTechnology(topic, desiredTechnologies);
            }
            return isRequestedOnlyAsBroadTechnology(topic, desiredTechnologies);
        });
    }

    private boolean isIntroductoryTopic(Topic topic) {
        return Optional.ofNullable(topic.getSequenceNumber()).orElse(0) <= 20
                || topic.getTitle().toLowerCase().startsWith("основы");
    }

    private boolean isRequestedOnlyAsBroadTechnology(Topic topic, Set<String> desiredTechnologies) {
        if (desiredTechnologies == null || desiredTechnologies.isEmpty()) {
            return false;
        }
        return desiredTechnologies.stream()
                .filter(technology -> matchesDirectInterest(topic, technology))
                .allMatch(this::isBroadTechnology);
    }

    private boolean isBroadTechnology(String technology) {
        if (technology == null) {
            return false;
        }
        return Set.of("python", "java", "javascript", "html/css", "manual qa")
                .contains(technology.trim().toLowerCase());
    }

    private Set<String> resolveRequiredTopicIds(
            UserProfile profile,
            Set<String> desiredTechnologies,
            Set<String> directTargetTopicIds,
            List<Topic> topics,
            List<TopicDependency> dependencies,
            Map<String, UserProgress> progressByTopic
    ) {
        Set<String> topicIds = topics.stream().map(Topic::getId).collect(Collectors.toSet());
        Set<String> required = new LinkedHashSet<>(directTargetTopicIds);

        Map<String, List<String>> prereqByTopic = dependencies.stream()
                .collect(Collectors.groupingBy(TopicDependency::getTopicId,
                        Collectors.mapping(TopicDependency::getDependsOnTopicId, Collectors.toList())));
        Map<String, List<String>> dependentsByTopic = dependencies.stream()
                .collect(Collectors.groupingBy(TopicDependency::getDependsOnTopicId,
                        Collectors.mapping(TopicDependency::getTopicId, Collectors.toList())));

        int depth = prerequisiteDepth(profile);
        Queue<TopicDepth> queue = new ArrayDeque<>(directTargetTopicIds.stream()
                .map(topicId -> new TopicDepth(topicId, 0))
                .toList());
        while (!queue.isEmpty()) {
            TopicDepth current = queue.poll();
            if (current.depth() >= depth) {
                continue;
            }
            for (String prerequisite : prereqByTopic.getOrDefault(current.topicId(), List.of())) {
                if (topicIds.contains(prerequisite)) {
                    required.add(prerequisite);
                    queue.add(new TopicDepth(prerequisite, current.depth() + 1));
                }
            }
        }

        addWeakDiagnosticAncestors(required, directTargetTopicIds, topics, prereqByTopic, dependentsByTopic, progressByTopic);
        return required;
    }

    private int prerequisiteDepth(UserProfile profile) {
        SkillLevel level = profile == null ? SkillLevel.BEGINNER : profile.getCurrentLevel();
        if (level == SkillLevel.ADVANCED) {
            return 0;
        }
        if (level == SkillLevel.INTERMEDIATE) {
            return 1;
        }
        return Integer.MAX_VALUE;
    }

    private void addWeakDiagnosticAncestors(
            Set<String> required,
            Set<String> directTargetTopicIds,
            List<Topic> topics,
            Map<String, List<String>> prereqByTopic,
            Map<String, List<String>> dependentsByTopic,
            Map<String, UserProgress> progressByTopic
    ) {
        Set<String> topicIds = topics.stream().map(Topic::getId).collect(Collectors.toSet());
        Set<String> ancestors = new HashSet<>();
        Queue<String> queue = new ArrayDeque<>(directTargetTopicIds);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            for (String prerequisite : prereqByTopic.getOrDefault(current, List.of())) {
                if (topicIds.contains(prerequisite) && ancestors.add(prerequisite)) {
                    queue.add(prerequisite);
                }
            }
        }

        progressByTopic.forEach((topicId, progress) -> {
            if (!ancestors.contains(topicId)) {
                return;
            }
            if (progress.getStatus() == TopicMasteryStatus.NOT_MASTERED || progress.getStatus() == TopicMasteryStatus.PARTIALLY_MASTERED) {
                required.add(topicId);
                dependentsByTopic.getOrDefault(topicId, List.of()).stream()
                        .filter(required::contains)
                        .findAny()
                        .ifPresent(dependent -> required.add(topicId));
            }
        });
    }

    private boolean matchesInterest(Topic topic, String technology) {
        if (technology == null || technology.isBlank()) {
            return false;
        }
        String normalized = technology.trim().toLowerCase();
        return topic.getTechnology().toLowerCase().contains(normalized)
                || topic.getTitle().toLowerCase().contains(normalized)
                || topic.getDescription().toLowerCase().contains(normalized);
    }

    private boolean matchesDirectInterest(Topic topic, String technology) {
        if (technology == null || technology.isBlank()) {
            return false;
        }
        String normalized = technology.trim().toLowerCase();
        return topic.getTechnology().toLowerCase().contains(normalized)
                || topic.getTitle().toLowerCase().contains(normalized);
    }

    private void addGoalBasedTargets(UserProfile profile, List<Topic> topics, Set<String> required) {
        if (profile == null || profile.getProfessionalGoals() == null) {
            return;
        }
        String goals = profile.getProfessionalGoals().toLowerCase();
        if (goals.contains("портфолио") || goals.contains("проект") || goals.contains("работ")) {
            topics.stream()
                    .filter(topic -> topic.getTechnology().equalsIgnoreCase("Portfolio"))
                    .map(Topic::getId)
                    .forEach(required::add);
        }
        if (goals.contains("деплой") || goals.contains("docker") || goals.contains("ci")) {
            topics.stream()
                    .filter(topic -> Set.of("Docker", "CI", "Vite").contains(topic.getTechnology()))
                    .map(Topic::getId)
                    .forEach(required::add);
        }
        if (goals.contains("безопас") || goals.contains("jwt") || goals.contains("авторизац")) {
            topics.stream()
                    .filter(topic -> topic.getId().contains("auth-security"))
                    .map(Topic::getId)
                    .forEach(required::add);
        }
    }

    private List<String> topologicalTopicIds(List<Topic> topics, List<TopicDependency> dependencies, Set<String> desiredTechnologies) {
        Graph<String, DefaultEdge> graph = new DirectedAcyclicGraph<>(DefaultEdge.class);
        Set<String> topicIds = topics.stream().map(Topic::getId).collect(Collectors.toSet());
        topicIds.forEach(graph::addVertex);
        dependencies.stream()
                .filter(dep -> topicIds.contains(dep.getTopicId()) && topicIds.contains(dep.getDependsOnTopicId()))
                .forEach(dep -> graph.addEdge(dep.getDependsOnTopicId(), dep.getTopicId()));

        Map<String, Topic> topicById = topics.stream().collect(Collectors.toMap(Topic::getId, topic -> topic));
        Map<String, Integer> incomingCount = graph.vertexSet().stream()
                .collect(Collectors.toMap(id -> id, graph::inDegreeOf));
        List<String> available = incomingCount.entrySet().stream()
                .filter(entry -> entry.getValue() == 0)
                .map(Map.Entry::getKey)
                .collect(Collectors.toCollection(ArrayList::new));
        List<String> ordered = new ArrayList<>();
        while (!available.isEmpty()) {
            available.sort(Comparator
                    .comparing((String id) -> desiredPriority(topicById.get(id), desiredTechnologies))
                    .thenComparing(id -> topicById.get(id).getSequenceNumber()));
            String current = available.remove(0);
            ordered.add(current);
            for (DefaultEdge edge : graph.outgoingEdgesOf(current)) {
                String target = graph.getEdgeTarget(edge);
                int nextCount = incomingCount.computeIfPresent(target, (id, count) -> count - 1);
                if (nextCount == 0) {
                    available.add(target);
                }
            }
        }
        return ordered;
    }

    private int desiredPriority(Topic topic, Set<String> desiredTechnologies) {
        if (topic == null || desiredTechnologies == null || desiredTechnologies.isEmpty()) {
            return 0;
        }
        return desiredTechnologies.stream().anyMatch(technology -> matchesDirectInterest(topic, technology)) ? 0 : 1;
    }

    private boolean isMastered(UserProgress progress) {
        return progress != null && progress.getStatus() == TopicMasteryStatus.MASTERED;
    }

    private RouteItemMode modeFor(UserProfile profile, UserProgress progress, String topicId, Set<String> directTargetTopicIds) {
        if (progress != null && progress.getStatus() == TopicMasteryStatus.PARTIALLY_MASTERED) {
            return RouteItemMode.PRACTICE_ONLY;
        }
        SkillLevel level = profile == null ? SkillLevel.BEGINNER : profile.getCurrentLevel();
        if ((level == SkillLevel.BASIC || level == SkillLevel.INTERMEDIATE || level == SkillLevel.ADVANCED)
                && !directTargetTopicIds.contains(topicId)
                && (progress == null || progress.getStatus() != TopicMasteryStatus.NOT_MASTERED)) {
            return RouteItemMode.PRACTICE_ONLY;
        }
        return RouteItemMode.FULL;
    }

    private void updateProgress(String userId, String topicId, TopicMasteryStatus status, int score) {
        UserProgress progress = progressRepository.findByUserIdAndTopicId(userId, topicId).orElseGet(UserProgress::new);
        progress.setUserId(userId);
        progress.setTopicId(topicId);
        progress.setStatus(status);
        progress.setLastScore(score);
        progress.setAttempts(Optional.ofNullable(progress.getAttempts()).orElse(0) + 1);
        progressRepository.save(progress);
    }

    private void unlockNext(String routeId) {
        routeItemRepository.findFirstByRouteIdAndStatusInOrderByPositionAsc(routeId, List.of(RouteItemStatus.AVAILABLE, RouteItemStatus.IN_PROGRESS, RouteItemStatus.NEEDS_REVIEW))
                .ifPresentOrElse(item -> {
                }, () -> routeItemRepository.findFirstByRouteIdAndStatusInOrderByPositionAsc(routeId, List.of(RouteItemStatus.LOCKED))
                        .ifPresent(next -> {
                            next.setStatus(RouteItemStatus.AVAILABLE);
                            routeItemRepository.save(next);
                        }));
    }

    private List<Material> additionalMaterials(String topicId) {
        return materialRepository.findByTopicIdAndAdditionalOrderByPositionAsc(topicId, true);
    }

    private List<String> addWeakPrerequisites(LearningRoute route, String userId, String topicId) {
        List<LearningRouteItem> items = routeItemRepository.findByRouteIdOrderByPositionAsc(route.getId());
        Set<String> routeTopicIds = items.stream().map(LearningRouteItem::getTopicId).collect(Collectors.toSet());
        Map<String, UserProgress> progressByTopic = progressRepository.findByUserId(userId).stream()
                .collect(Collectors.toMap(UserProgress::getTopicId, progress -> progress));
        int currentPosition = items.stream()
                .filter(item -> item.getTopicId().equals(topicId))
                .findFirst()
                .map(LearningRouteItem::getPosition)
                .orElse(items.size() + 1);
        List<String> added = new ArrayList<>();
        for (TopicDependency dependency : dependencyRepository.findByTopicId(topicId)) {
            String prerequisiteId = dependency.getDependsOnTopicId();
            if (routeTopicIds.contains(prerequisiteId) || isMastered(progressByTopic.get(prerequisiteId))) {
                continue;
            }
            LearningRouteItem item = new LearningRouteItem();
            item.setRouteId(route.getId());
            item.setUserId(userId);
            item.setTopicId(prerequisiteId);
            item.setPosition(currentPosition);
            item.setMode(RouteItemMode.ADDITIONAL_SUPPORT);
            item.setSource(RouteItemSource.ADAPTATION);
            item.setStatus(RouteItemStatus.AVAILABLE);
            routeItemRepository.save(item);
            added.add(prerequisiteId);
        }
        normalizePositions(route.getId());
        return added;
    }

    private void normalizePositions(String routeId) {
        List<LearningRouteItem> items = routeItemRepository.findByRouteIdOrderByPositionAsc(routeId);
        for (int i = 0; i < items.size(); i++) {
            LearningRouteItem item = items.get(i);
            item.setPosition(i + 1);
            routeItemRepository.save(item);
        }
    }

    private List<String> validateDependencyOrder(List<String> topicIds) {
        Map<String, Integer> positionByTopic = new HashMap<>();
        for (int i = 0; i < topicIds.size(); i++) {
            positionByTopic.put(topicIds.get(i), i);
        }
        return dependencyRepository.findAll().stream()
                .filter(dep -> positionByTopic.containsKey(dep.getTopicId()) && positionByTopic.containsKey(dep.getDependsOnTopicId()))
                .filter(dep -> positionByTopic.get(dep.getDependsOnTopicId()) > positionByTopic.get(dep.getTopicId()))
                .map(dep -> "Topic " + dep.getTopicId() + " must be after prerequisite " + dep.getDependsOnTopicId())
                .toList();
    }

    private void saveChange(String routeId, String userId, String topicId, RouteChangeType type, String description) {
        RouteChange change = new RouteChange();
        change.setRouteId(routeId);
        change.setUserId(userId);
        change.setTopicId(topicId);
        change.setType(type);
        change.setDescription(description);
        routeChangeRepository.save(change);
        progressEventService.record(userId, routeId, topicId, ProgressEventType.ROUTE_CHANGED, null, description);
    }

    private void ensureUser(LearningRoute route, String userId) {
        if (!route.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Route does not belong to userId=" + userId);
        }
    }

    private RouteItemDto toDto(LearningRouteItem item, Topic topic) {
        return new RouteItemDto(
                item.getId(),
                item.getTopicId(),
                topic == null ? item.getTopicId() : topic.getTitle(),
                topic == null ? null : topic.getTechnology(),
                item.getPosition(),
                item.getMode(),
                item.getStatus(),
                item.getSource()
        );
    }

    private record TopicDepth(String topicId, int depth) {
    }
}
