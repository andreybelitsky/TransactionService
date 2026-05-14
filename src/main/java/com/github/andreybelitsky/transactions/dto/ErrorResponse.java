package com.github.andreybelitsky.transactions.dto;

import java.util.Map;

public record ErrorResponse(
        String title,
        String message,
        Map<String, String> errors
) {
    public static ErrorResponse of(String title, String message) {
        return new ErrorResponse(title, message, Map.of());
    }

    public static ErrorResponse of(String title, String message, Map<String, String> errors) {
        return new ErrorResponse(title, message, errors);
    }
}
