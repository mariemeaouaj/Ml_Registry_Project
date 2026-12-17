package com.example.mlregistry.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Transforme toutes les exceptions en réponses JSON uniformes. */
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    public record ApiError(String error, String message) {}

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiError> api(ApiException e) {
        return reply(e.status, e.code, e.getMessage());
    }

    // {id} qui n'est pas un UUID, ?page=abc ...
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> params(MethodArgumentTypeMismatchException e) {
        return reply(HttpStatus.BAD_REQUEST, "PARAMS_NOT_VALID", "Paramètre invalide : " + e.getName());
    }

    // règles @Size, @Email, @Pattern ... non respectées
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException e) {
        String details = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " : " + f.getDefaultMessage())
                .sorted()
                .reduce((a, b) -> a + " ; " + b)
                .orElse("Corps invalide");
        return reply(HttpStatus.BAD_REQUEST, "BODY_NOT_VALID", details);
    }

    // JSON mal formé, clé inconnue, mauvais type
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> unreadable(HttpMessageNotReadableException e) {
        return reply(HttpStatus.BAD_REQUEST, "BODY_NOT_VALID", "JSON mal formé ou clé invalide");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> mediaType(HttpMediaTypeNotSupportedException e) {
        return reply(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "BODY_NOT_VALID", "Utilisez Content-Type: application/json");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> path(NoResourceFoundException e) {
        return reply(HttpStatus.NOT_FOUND, "PATH_NOT_FOUND", "Chemin inexistant, consultez la documentation");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> method(HttpRequestMethodNotSupportedException e) {
        return reply(HttpStatus.METHOD_NOT_ALLOWED, "PATH_NOT_FOUND", "Méthode non autorisée sur ce chemin");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> server(Exception e) {
        log.error("Erreur serveur", e);
        return reply(HttpStatus.INTERNAL_SERVER_ERROR, "SERVER_ERROR", "Erreur serveur, réessayez plus tard");
    }

    private ResponseEntity<ApiError> reply(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(new ApiError(code, message));
    }
}
