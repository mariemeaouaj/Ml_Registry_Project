package com.example.mlregistry.service;

import com.example.mlregistry.dto.Inputs.ModelInput;
import com.example.mlregistry.dto.Views.*;
import com.example.mlregistry.exception.ApiException;
import com.example.mlregistry.model.MlModel;
import com.example.mlregistry.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ModelService {
    private final MlModelRepository models;
    private final UserRepository users;
    private final EvaluationRepository evaluations;

    public ModelService(MlModelRepository models, UserRepository users, EvaluationRepository evaluations) {
        this.models = models;
        this.users = users;
        this.evaluations = evaluations;
    }

    public ListResponse<ModelPreview> list(int page, int limit) {
        return Paging.toResponse(models.findAll(Paging.of(page, limit, "publishDate")), ModelPreview::of);
    }

    public ListResponse<ModelPreview> listByUser(UUID userId, int page, int limit) {
        if (!users.existsById(userId)) throw ApiException.notFound();
        return Paging.toResponse(models.findByOwnerId(userId, Paging.of(page, limit, "publishDate")), ModelPreview::of);
    }

    public ListResponse<ModelPreview> listByTag(String tag, int page, int limit) {
        return Paging.toResponse(models.findByTagsContaining(tag, Paging.of(page, limit, "publishDate")), ModelPreview::of);
    }

    public List<String> tags() {
        return models.findAllTags();
    }

    public ModelFull get(UUID id) {
        return ModelFull.of(find(id));
    }

    public ModelFull create(ModelInput in) {
        MlModel m = new MlModel();
        m.owner = users.findById(in.owner())
                .orElseThrow(() -> ApiException.badBody("owner : utilisateur inexistant"));
        m.publishDate = Instant.now();
        apply(m, in);
        m.downloads = 0; // valeur initiale imposée
        return ModelFull.of(models.save(m));
    }

    public ModelFull update(UUID id, ModelInput in) {
        MlModel m = find(id);
        if (in.owner() != null) throw ApiException.badBody("owner ne peut pas être modifié");
        apply(m, in);
        return ModelFull.of(m);
    }

    public DeletedId delete(UUID id) {
        MlModel m = find(id);
        evaluations.deleteByModelId(id);
        models.delete(m);
        return new DeletedId(id);
    }

    private MlModel find(UUID id) {
        return models.findById(id).orElseThrow(ApiException::notFound);
    }

    private void apply(MlModel m, ModelInput in) {
        if (in.name() != null) m.name = in.name();
        if (in.description() != null) m.description = in.description();
        if (in.framework() != null) m.framework = in.framework();
        if (in.version() != null) m.version = in.version();
        if (in.artifactUrl() != null) m.artifactUrl = in.artifactUrl();
        if (in.downloads() != null) m.downloads = in.downloads();
        if (in.tags() != null) m.tags = new LinkedHashSet<>(in.tags());
    }
}
