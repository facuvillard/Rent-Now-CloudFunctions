package com.rentnow.api.error;

import org.springframework.http.HttpStatus;
import java.util.Map;

public class ApiException extends RuntimeException {
    public final HttpStatus status;
    public final Map<String, String> errors;

    public ApiException(HttpStatus status, String message) { this(status, message, Map.of()); }
    public ApiException(HttpStatus status, String message, Map<String, String> errors) {
        super(message);
        this.status = status;
        this.errors = errors;
    }

    public static ApiException badRequest(String m) { return new ApiException(HttpStatus.BAD_REQUEST, m); }
    public static ApiException unauthorized(String m) { return new ApiException(HttpStatus.UNAUTHORIZED, m); }
    public static ApiException forbidden() { return new ApiException(HttpStatus.FORBIDDEN, "No tenés permiso para esta operación"); }
    public static ApiException notFound(String what) { return new ApiException(HttpStatus.NOT_FOUND, what + " no existe"); }
    public static ApiException conflict(String m) { return new ApiException(HttpStatus.CONFLICT, m); }
}
