package com.example.mlregistry.dto;

import com.example.mlregistry.model.Location;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

/** Corps des requêtes POST et PATCH. */
public final class Inputs {

    /** Groupe des règles appliquées seulement à la création (champs obligatoires). */
    public interface OnCreate {}

    public record UserInput(
            @Pattern(regexp = "mr|miss|dr|") String title,
            @NotNull(groups = OnCreate.class) @Size(min = 2, max = 50) String firstName,
            @NotNull(groups = OnCreate.class) @Size(min = 2, max = 50) String lastName,
            @NotBlank(groups = OnCreate.class) @Email String email,
            @Size(min = 2, max = 100) String organization,
            @PastOrPresent LocalDate dateOfBirth,
            String phone,
            @URL String picture,
            @Valid Location location) {

        @AssertTrue(message = "dateOfBirth doit être après le 01/01/1900")
        public boolean isDateOfBirthAfter1900() {
            return dateOfBirth == null || !dateOfBirth.isBefore(LocalDate.of(1900, 1, 1));
        }
    }

    public record ModelInput(
            @NotNull(groups = OnCreate.class) @Size(min = 3, max = 50) String name,
            @Size(min = 6, max = 1000) String description,
            @NotNull(groups = OnCreate.class)
            @Pattern(regexp = "pytorch|tensorflow|sklearn|xgboost|other") String framework,
            @NotBlank(groups = OnCreate.class) @Pattern(regexp = "\\d+\\.\\d+\\.\\d+") String version,
            @URL @Size(min = 6, max = 200) String artifactUrl,
            @PositiveOrZero Long downloads,
            Set<@NotBlank @Size(max = 50) String> tags,
            @NotNull(groups = OnCreate.class) UUID owner) {
    }

    public record EvaluationInput(
            @NotNull(groups = OnCreate.class) @Pattern(regexp = "accuracy|f1|auc|rmse|mae") String metric,
            @NotNull(groups = OnCreate.class) @PositiveOrZero Double value,
            @Size(min = 2, max = 100) String datasetName,
            @Size(min = 2, max = 500) String comment,
            @NotNull(groups = OnCreate.class) UUID author,
            @NotNull(groups = OnCreate.class) UUID model) {

        @AssertTrue(message = "value doit être entre 0 et 1 pour accuracy, f1 et auc")
        public boolean isValueInRange() {
            if (metric == null || value == null) return true;
            boolean ratio = metric.equals("accuracy") || metric.equals("f1") || metric.equals("auc");
            return !ratio || value <= 1;
        }
    }
}
