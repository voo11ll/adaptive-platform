package com.example.learningplatform.service;

import com.example.learningplatform.dto.DiagnosticResultDto;
import com.example.learningplatform.dto.DiagnosticQuestionDto;
import com.example.learningplatform.dto.DiagnosticSubmitRequest;
import com.example.learningplatform.dto.DiagnosticTopicResultDto;
import com.example.learningplatform.dto.RouteDto;
import com.example.learningplatform.entity.DiagnosticQuestion;
import com.example.learningplatform.entity.DiagnosticResult;
import com.example.learningplatform.entity.DiagnosticTopicResult;
import com.example.learningplatform.entity.ProgressEventType;
import com.example.learningplatform.entity.Topic;
import com.example.learningplatform.entity.TopicMasteryStatus;
import com.example.learningplatform.entity.UserProgress;
import com.example.learningplatform.repository.DiagnosticQuestionRepository;
import com.example.learningplatform.repository.DiagnosticResultRepository;
import com.example.learningplatform.repository.DiagnosticTopicResultRepository;
import com.example.learningplatform.repository.TopicRepository;
import com.example.learningplatform.repository.UserProgressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DiagnosticService {

    private final DiagnosticQuestionRepository questionRepository;
    private final DiagnosticResultRepository resultRepository;
    private final DiagnosticTopicResultRepository topicResultRepository;
    private final TopicRepository topicRepository;
    private final UserProgressRepository progressRepository;
    private final RouteService routeService;
    private final ProgressEventService progressEventService;

    public List<DiagnosticQuestionDto> publicQuestions(com.example.learningplatform.entity.Direction direction) {
        return questions(direction).stream()
                .map(question -> new DiagnosticQuestionDto(
                        question.getId(),
                        question.getDirection(),
                        question.getTopicId(),
                        question.getQuestionText(),
                        question.getOptionsText(),
                        question.getDifficulty()
                ))
                .toList();
    }

    private List<DiagnosticQuestion> questions(com.example.learningplatform.entity.Direction direction) {
        return questionRepository.findByDirection(direction).stream().limit(25).toList();
    }

    @Transactional
    public DiagnosticResultDto submit(String userId, DiagnosticSubmitRequest request) {
        List<DiagnosticQuestion> questions = questions(request.direction());
        Map<String, List<DiagnosticQuestion>> byTopic = questions.stream()
                .collect(Collectors.groupingBy(DiagnosticQuestion::getTopicId));
        Map<String, Topic> topics = topicRepository.findAllById(byTopic.keySet()).stream()
                .collect(Collectors.toMap(Topic::getId, topic -> topic));

        DiagnosticResult result = new DiagnosticResult();
        result.setUserId(userId);
        result.setDirection(request.direction());
        result = resultRepository.save(result);

        int correctTotal = 0;
        int questionTotal = 0;
        for (Map.Entry<String, List<DiagnosticQuestion>> entry : byTopic.entrySet()) {
            String topicId = entry.getKey();
            List<DiagnosticQuestion> topicQuestions = entry.getValue();
            int correct = (int) topicQuestions.stream()
                    .filter(question -> Optional.ofNullable(request.answers().get(question.getId()))
                            .map(answer -> answer.equalsIgnoreCase(question.getCorrectAnswer()))
                            .orElse(false))
                    .count();
            int score = topicQuestions.isEmpty() ? 0 : (int) Math.round((correct * 100.0) / topicQuestions.size());
            correctTotal += correct;
            questionTotal += topicQuestions.size();

            TopicMasteryStatus status = masteryStatus(score);
            DiagnosticTopicResult topicResult = new DiagnosticTopicResult();
            topicResult.setDiagnosticResultId(result.getId());
            topicResult.setUserId(userId);
            topicResult.setTopicId(topicId);
            topicResult.setScore(score);
            topicResult.setStatus(status);
            topicResultRepository.save(topicResult);
            upsertProgress(userId, topicId, status, score);
        }

        int totalScore = questionTotal == 0 ? 0 : (int) Math.round((correctTotal * 100.0) / questionTotal);
        result.setTotalScore(totalScore);
        result = resultRepository.save(result);

        RouteDto route = routeService.generateRoute(userId, request.direction());
        progressEventService.record(userId, route.id(), null, ProgressEventType.DIAGNOSTIC_COMPLETED, totalScore, "Diagnostic completed");

        String resultId = result.getId();
        List<DiagnosticTopicResultDto> topicResults = topicResultRepository.findByDiagnosticResultId(resultId).stream()
                .map(topicResult -> new DiagnosticTopicResultDto(
                        topicResult.getTopicId(),
                        Optional.ofNullable(topics.get(topicResult.getTopicId())).map(Topic::getTitle).orElse(topicResult.getTopicId()),
                        topicResult.getScore(),
                        topicResult.getStatus()
                ))
                .toList();
        return new DiagnosticResultDto(resultId, totalScore, route.id(), topicResults);
    }

    private TopicMasteryStatus masteryStatus(int score) {
        if (score >= 80) {
            return TopicMasteryStatus.MASTERED;
        }
        if (score >= 50) {
            return TopicMasteryStatus.PARTIALLY_MASTERED;
        }
        return TopicMasteryStatus.NOT_MASTERED;
    }

    private void upsertProgress(String userId, String topicId, TopicMasteryStatus status, int score) {
        UserProgress progress = progressRepository.findByUserIdAndTopicId(userId, topicId).orElseGet(UserProgress::new);
        progress.setUserId(userId);
        progress.setTopicId(topicId);
        progress.setStatus(status);
        progress.setLastScore(score);
        progress.setAttempts(Optional.ofNullable(progress.getAttempts()).orElse(0));
        progressRepository.save(progress);
    }
}
