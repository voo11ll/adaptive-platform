package com.example.learningplatform.repository;

import com.example.learningplatform.entity.UserMaterialNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserMaterialNoteRepository extends JpaRepository<UserMaterialNote, String> {
    List<UserMaterialNote> findByUserIdAndTopicIdOrderByUpdatedAtDesc(String userId, String topicId);

    List<UserMaterialNote> findByUserIdAndFavoriteTrueOrderByUpdatedAtDesc(String userId);

    Optional<UserMaterialNote> findByUserIdAndMaterialId(String userId, String materialId);
}
