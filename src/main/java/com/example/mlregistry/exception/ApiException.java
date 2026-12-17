package com.example.mlregistry.exception;

import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {
    public final HttpStatus status;
    public final String code;

    public ApiException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public static ApiException notFound() {
        return new ApiException(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "L'élément demandé n'existe pas");
    }

    public static ApiException badBody(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, "BODY_NOT_VALID", message);
    }

    public static ApiException badParams(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, "PARAMS_NOT_VALID", message);
    }
}
