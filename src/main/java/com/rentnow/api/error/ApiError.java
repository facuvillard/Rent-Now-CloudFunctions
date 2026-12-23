package com.rentnow.api.error;

import java.util.Map;

public record ApiError(String status, String message, Map<String, String> errors) {
    public static ApiError of(String message) { return new ApiError("ERROR", message, Map.of()); }
}
