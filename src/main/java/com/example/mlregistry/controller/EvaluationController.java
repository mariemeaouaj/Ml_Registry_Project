package com.example.mlregistry.controller;

import com.example.mlregistry.dto.Inputs.*;
import com.example.mlregistry.dto.Views.*;
import com.example.mlregistry.service.EvaluationService;
import jakarta.validation.groups.Default;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/evaluations")
public class EvaluationController {
    private final EvaluationService evaluations;

    public EvaluationController(EvaluationService evaluations) {
        this.evaluations = evaluations;
    }

    @GetMapping
    public ListResponse<EvaluationView> list(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int limit) {
        return evaluations.list(page, limit);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EvaluationView create(@Validated({Default.class, OnCreate.class}) @RequestBody EvaluationInput in) {
        return evaluations.create(in);
    }

    @DeleteMapping("/{id}")
    public DeletedId delete(@PathVariable UUID id) {
        return evaluations.delete(id);
    }
}
