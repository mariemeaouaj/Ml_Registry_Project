package com.example.mlregistry.dto;

import com.example.mlregistry.model.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Objets renvoyés au client (on n'expose jamais directement les entités). */
public final class Views {

    public record ListResponse<T>(List<T> data, long total, int page, int limit) {}

    public record DeletedId(UUID id) {}

    public record UserPreview(UUID id, String title, String firstName, String lastName, String picture) {
        public static UserPreview of(User u) {
            return new UserPreview(u.id, u.title, u.firstName, u.lastName, u.picture);
        }
    }

    public record UserFull(UUID id, String title, String firstName, String lastName, String email,
                           String organization, LocalDate dateOfBirth, Instant registerDate,
                           String phone, String picture, Location location) {
        public static UserFull of(User u) {
            return new UserFull(u.id, u.title, u.firstName, u.lastName, u.email, u.organization,
                    u.dateOfBirth, u.registerDate, u.phone, u.picture, u.location);
        }
    }

    public record ModelPreview(UUID id, String name, String description, String framework, String version,
                               long downloads, Set<String> tags, Instant publishDate, UserPreview owner) {
        public static ModelPreview of(MlModel m) {
            String d = m.description;
            if (d != null && d.length() > 50) d = d.substring(0, 50);
            return new ModelPreview(m.id, m.name, d, m.framework, m.version, m.downloads,
                    Set.copyOf(m.tags), m.publishDate, UserPreview.of(m.owner));
        }
    }

    public record ModelFull(UUID id, String name, String description, String framework, String version,
                            String artifactUrl, long downloads, Set<String> tags, Instant publishDate,
                            UserPreview owner) {
        public static ModelFull of(MlModel m) {
            return new ModelFull(m.id, m.name, m.description, m.framework, m.version, m.artifactUrl,
                    m.downloads, Set.copyOf(m.tags), m.publishDate, UserPreview.of(m.owner));
        }
    }

    public record EvaluationView(UUID id, String metric, double value, String datasetName, String comment,
                                 UserPreview author, UUID model, Instant publishDate) {
        public static EvaluationView of(Evaluation e) {
            return new EvaluationView(e.id, e.metric, e.value, e.datasetName, e.comment,
                    UserPreview.of(e.author), e.model.id, e.publishDate);
        }
    }
}
