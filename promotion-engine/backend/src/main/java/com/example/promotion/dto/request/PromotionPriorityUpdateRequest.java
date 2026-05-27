package com.example.promotion.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PromotionPriorityUpdateRequest(
        @NotNull Long id,
        @Min(1) int priority) {
}
