package com.example.promotion.dto.request;

import com.example.promotion.domain.enums.PromotionType;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PromotionCreateRequest(
        @NotBlank String name,
        String description,
        @NotNull PromotionType type,
        @NotNull JsonNode config,
        @Min(1) int priority) {
}
