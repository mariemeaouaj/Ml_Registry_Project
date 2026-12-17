package com.example.mlregistry.controller;

import com.example.mlregistry.dto.Views.*;
import com.example.mlregistry.service.ModelService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/tags")
public class TagController {
    private final ModelService models;

    public TagController(ModelService models) {
        this.models = models;
    }

    // la liste des tags suit aussi la structure "List" (tout sur une seule page)
    @GetMapping
    public ListResponse<String> list() {
        List<String> tags = models.tags();
        return new ListResponse<>(tags, tags.size(), 1, tags.size());
    }

    @GetMapping("/{tag}/models")
    public ListResponse<ModelPreview> models(@PathVariable String tag,
                                             @RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int limit) {
        return models.listByTag(tag, page, limit);
    }
}
