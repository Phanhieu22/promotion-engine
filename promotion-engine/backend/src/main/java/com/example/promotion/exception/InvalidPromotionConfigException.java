package com.example.promotion.exception;

import java.util.List;

public class InvalidPromotionConfigException extends RuntimeException {
    private final List<String> errors;

    public InvalidPromotionConfigException(List<String> errors) {
        super("Invalid promotion configuration");
        this.errors = errors;
    }

    public List<String> getErrors() {
        return errors;
    }
}
