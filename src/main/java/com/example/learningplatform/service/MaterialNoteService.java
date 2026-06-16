package com.example.learningplatform.service;

import com.example.learningplatform.dto.MaterialNoteDto;
import com.example.learningplatform.dto.MaterialNoteRequest;
import com.example.learningplatform.entity.Material;
import com.example.learningplatform.entity.UserMaterialNote;
import com.example.learningplatform.repository.MaterialRepository;
import com.example.learningplatform.repository.UserMaterialNoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MaterialNoteService {

    private final MaterialRepository materialRepository;
    private final UserMaterialNoteRepository noteRepository;

    public List<MaterialNoteDto> getByTopic(String userId, String topicId) {
        return noteRepository.findByUserIdAndTopicIdOrderByUpdatedAtDesc(userId, topicId).stream()
                .map(this::toDto)
                .toList();
    }

    public List<MaterialNoteDto> favorites(String userId) {
        return noteRepository.findByUserIdAndFavoriteTrueOrderByUpdatedAtDesc(userId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public MaterialNoteDto save(String userId, MaterialNoteRequest request) {
        Material material = materialRepository.findById(request.materialId())
                .orElseThrow(() -> new IllegalArgumentException("Материал не найден: " + request.materialId()));
        if (!material.getTopicId().equals(request.topicId())) {
            throw new IllegalArgumentException("Материал не относится к выбранной теме");
        }

        UserMaterialNote note = noteRepository.findByUserIdAndMaterialId(userId, request.materialId())
                .orElseGet(UserMaterialNote::new);
        note.setUserId(userId);
        note.setMaterialId(request.materialId());
        note.setTopicId(request.topicId());
        note.setNote(request.note() == null ? "" : request.note().trim());
        note.setFavorite(request.favorite());
        return toDto(noteRepository.save(note));
    }

    private MaterialNoteDto toDto(UserMaterialNote note) {
        return new MaterialNoteDto(
                note.getId(),
                note.getMaterialId(),
                note.getTopicId(),
                note.getNote(),
                note.isFavorite(),
                note.getUpdatedAt()
        );
    }
}
