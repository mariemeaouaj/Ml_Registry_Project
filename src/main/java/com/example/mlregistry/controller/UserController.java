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
@RequestMapping("/users")
public class UserController {
    private final UserService users;
    private final ModelService models;
    private final EvaluationService evaluations;

    public UserController(UserService users, ModelService models, EvaluationService evaluations) {
        this.users = users;
        this.models = models;
        this.evaluations = evaluations;
    }

    @GetMapping
    public ListResponse<UserPreview> list(@RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int limit) {
        return users.list(page, limit);
    }

    @GetMapping("/{id}")
    public UserFull get(@PathVariable UUID id) {
        return users.get(id);
    }

    @PostMapping
    public ResponseEntity<UserFull> create(@Validated({Default.class, OnCreate.class}) @RequestBody UserInput in) {
        UserFull u = users.create(in);
        return ResponseEntity.created(URI.create("/users/" + u.id())).body(u);
    }

    @PatchMapping("/{id}")
    public UserFull update(@PathVariable UUID id, @Valid @RequestBody UserInput in) {
        return users.update(id, in);
    }

    @DeleteMapping("/{id}")
    public DeletedId delete(@PathVariable UUID id) {
        return users.delete(id);
    }

    @GetMapping("/{id}/models")
    public ListResponse<ModelPreview> models(@PathVariable UUID id,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int limit) {
        return models.listByUser(id, page, limit);
    }

    @GetMapping("/{id}/evaluations")
    public ListResponse<EvaluationView> evaluations(@PathVariable UUID id,
                                                    @RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int limit) {
        return evaluations.listByUser(id, page, limit);
    }
}
