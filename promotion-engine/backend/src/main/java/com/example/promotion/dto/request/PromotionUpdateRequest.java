package com.example.promotion.dto.request;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PromotionUpdateRequest(
        @NotBlank String name,
        String description,
        @NotNull JsonNode config,
        @Min(1) int priority) {
}
