package com.example.promotion.exception;

import java.time.Instant;
import java.util.List;

public record ValidationErrorResponse(
        int status,
        String error,
        String message,
        List<String> errors,
        Instant timestamp) {
}
