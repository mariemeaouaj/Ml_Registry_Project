package com.example.mlregistry.repository;

import com.example.mlregistry.model.Evaluation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface EvaluationRepository extends JpaRepository<Evaluation, UUID> {
    Page<Evaluation> findByModelId(UUID modelId, Pageable pageable);
    Page<Evaluation> findByAuthorId(UUID authorId, Pageable pageable);
    void deleteByModelId(UUID modelId);
    void deleteByAuthorId(UUID authorId);
    void deleteByModelOwnerId(UUID ownerId);
}
