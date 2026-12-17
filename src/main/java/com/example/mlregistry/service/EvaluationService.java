package com.example.mlregistry.service;

import com.example.mlregistry.dto.Inputs.EvaluationInput;
import com.example.mlregistry.dto.Views.*;
import com.example.mlregistry.exception.ApiException;
import com.example.mlregistry.model.Evaluation;
import com.example.mlregistry.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
public class EvaluationService {
    private final EvaluationRepository evaluations;
    private final MlModelRepository models;
    private final UserRepository users;

    public EvaluationService(EvaluationRepository evaluations, MlModelRepository models, UserRepository users) {
        this.evaluations = evaluations;
        this.models = models;
        this.users = users;
    }

    public ListResponse<EvaluationView> list(int page, int limit) {
        return Paging.toResponse(evaluations.findAll(Paging.of(page, limit, "publishDate")), EvaluationView::of);
    }

    public ListResponse<EvaluationView> listByModel(UUID modelId, int page, int limit) {
        if (!models.existsById(modelId)) throw ApiException.notFound();
        return Paging.toResponse(evaluations.findByModelId(modelId, Paging.of(page, limit, "publishDate")), EvaluationView::of);
    }

    public ListResponse<EvaluationView> listByUser(UUID userId, int page, int limit) {
        if (!users.existsById(userId)) throw ApiException.notFound();
        return Paging.toResponse(evaluations.findByAuthorId(userId, Paging.of(page, limit, "publishDate")), EvaluationView::of);
    }

    public EvaluationView create(EvaluationInput in) {
        Evaluation e = new Evaluation();
        e.author = users.findById(in.author())
                .orElseThrow(() -> ApiException.badBody("author : utilisateur inexistant"));
        e.model = models.findById(in.model())
                .orElseThrow(() -> ApiException.badBody("model : modèle inexistant"));
        e.metric = in.metric();
        e.value = in.value();
        e.datasetName = in.datasetName();
        e.comment = in.comment();
        e.publishDate = Instant.now();
        return EvaluationView.of(evaluations.save(e));
    }

    public DeletedId delete(UUID id) {
        Evaluation e = evaluations.findById(id).orElseThrow(ApiException::notFound);
        evaluations.delete(e);
        return new DeletedId(id);
    }
}
