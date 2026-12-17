package com.example.mlregistry.service;

import com.example.mlregistry.dto.Inputs.UserInput;
import com.example.mlregistry.dto.Views.*;
import com.example.mlregistry.exception.ApiException;
import com.example.mlregistry.model.User;
import com.example.mlregistry.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
public class UserService {
    private final UserRepository users;
    private final MlModelRepository models;
    private final EvaluationRepository evaluations;

    public UserService(UserRepository users, MlModelRepository models, EvaluationRepository evaluations) {
        this.users = users;
        this.models = models;
        this.evaluations = evaluations;
    }

    public ListResponse<UserPreview> list(int page, int limit) {
        return Paging.toResponse(users.findAll(Paging.of(page, limit, "registerDate")), UserPreview::of);
    }

    public UserFull get(UUID id) {
        return UserFull.of(find(id));
    }

    public UserFull create(UserInput in) {
        if (users.existsByEmailIgnoreCase(in.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "BODY_NOT_VALID", "email déjà utilisé");
        }
        User u = new User();
        u.email = in.email();
        u.registerDate = Instant.now();
        apply(u, in);
        return UserFull.of(users.save(u));
    }

    public UserFull update(UUID id, UserInput in) {
        User u = find(id);
        if (in.email() != null) throw ApiException.badBody("email ne peut pas être modifié");
        apply(u, in);
        return UserFull.of(u);
    }

    // Choix : suppression en cascade (voir la justification dans le rapport)
    public DeletedId delete(UUID id) {
        User u = find(id);
        evaluations.deleteByModelOwnerId(id); // évaluations reçues par ses modèles
        evaluations.deleteByAuthorId(id);     // évaluations qu'il a écrites
        models.deleteByOwnerId(id);
        users.delete(u);
        return new DeletedId(id);
    }

    private User find(UUID id) {
        return users.findById(id).orElseThrow(ApiException::notFound);
    }

    // on ne recopie que les champs réellement envoyés (non null)
    private void apply(User u, UserInput in) {
        if (in.title() != null) u.title = in.title();
        if (in.firstName() != null) u.firstName = in.firstName();
        if (in.lastName() != null) u.lastName = in.lastName();
        if (in.organization() != null) u.organization = in.organization();
        if (in.dateOfBirth() != null) u.dateOfBirth = in.dateOfBirth();
        if (in.phone() != null) u.phone = in.phone();
        if (in.picture() != null) u.picture = in.picture();
        if (in.location() != null) u.location = in.location();
    }
}
