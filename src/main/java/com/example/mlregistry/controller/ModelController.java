package com.example.mlregistry.controller;

import com.example.mlregistry.dto.Inputs.*;
import com.example.mlregistry.dto.Views.*;
import com.example.mlregistry.service.*;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/models")
public class ModelController {
    private final ModelService models;
    private final EvaluationService evaluations;

    public ModelController(ModelService models, EvaluationService evaluations) {
        this.models = models;
        this.evaluations = evaluations;
    }

    @GetMapping
    public ListResponse<ModelPreview> list(@RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int limit) {
        return models.list(page, limit);
    }

    @GetMapping("/{id}")
    public ModelFull get(@PathVariable UUID id) {
        return models.get(id);
    }

    @PostMapping
    public ResponseEntity<ModelFull> create(@Validated({Default.class, OnCreate.class}) @RequestBody ModelInput in) {
        ModelFull m = models.create(in);
        return ResponseEntity.created(URI.create("/models/" + m.id())).body(m);
    }

    @PatchMapping("/{id}")
    public ModelFull update(@PathVariable UUID id, @Valid @RequestBody ModelInput in) {
        return models.update(id, in);
    }

    @DeleteMapping("/{id}")
    public DeletedId delete(@PathVariable UUID id) {
        return models.delete(id);
    }

    @GetMapping("/{id}/evaluations")
    public ListResponse<EvaluationView> evaluations(@PathVariable UUID id,
                                                    @RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int limit) {
        return evaluations.listByModel(id, page, limit);
    }
}
